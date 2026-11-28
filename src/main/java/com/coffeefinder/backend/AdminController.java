package com.coffeefinder.backend;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;

/** Admin-only endpoints: dashboard data, list of all cafes, add cafe (with image upload). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CafeRepository cafeRepository;
    private final UserRepository userRepository;
    private final CafeIndexService cafeIndexService;

    public AdminController(CafeRepository cafeRepository, UserRepository userRepository,
                           CafeIndexService cafeIndexService) {
        this.cafeRepository = cafeRepository;
        this.userRepository = userRepository;
        this.cafeIndexService = cafeIndexService;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(@RequestParam double lat, @RequestParam double lon, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Error: Admin only.");
        if (!DistanceUtil.isValidCoordinate(lat, lon)) return ResponseEntity.badRequest().body("Error: Invalid coordinates.");

        List<Cafe> verified = new ArrayList<>();
        List<Cafe> pending = new ArrayList<>();
        for (Cafe c : cafeRepository.findAll()) {
            if (c.isVerified) verified.add(c); else pending.add(c);
        }
        for (Cafe c : verified) c.distance = DistanceUtil.haversineKm(lat, lon, c.lat, c.lon);

        List<Cafe> byRating = new ArrayList<>(verified);
        CafeSorter.quickSort(byRating, (a, b) -> {
            int c = Double.compare(b.rating, a.rating);
            return c != 0 ? c : Long.compare(a.id, b.id);
        });
        List<Cafe> byDistance = new ArrayList<>(verified);
        CafeSorter.quickSort(byDistance, (a, b) -> {
            int c = Double.compare(a.distance, b.distance);
            return c != 0 ? c : Long.compare(a.id, b.id);
        });

        List<Map<String, Object>> users = new ArrayList<>();
        for (User u : userRepository.findAll()) {          // never send passwords
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", u.name);
            m.put("email", u.email);
            m.put("role", u.role);
            users.add(m);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("totalCafes", verified.size());
        body.put("pendingCount", pending.size());
        body.put("totalUsers", users.size());
        body.put("topRated", byRating.subList(0, Math.min(10, byRating.size())));
        body.put("nearest", byDistance.subList(0, Math.min(10, byDistance.size())));
        body.put("pending", pending);
        body.put("users", users);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/cafes")
    public ResponseEntity<?> allCafes(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Error: Admin only.");
        return ResponseEntity.ok(cafeRepository.findAll());
    }

    @PostMapping(value = "/cafes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> addCafe(@RequestParam String name,
                                          @RequestParam String ownerName,
                                          @RequestParam String ownerEmail,
                                          @RequestParam double lat,
                                          @RequestParam double lon,
                                          @RequestParam(required = false) String address,
                                          @RequestParam(required = false) String phone,
                                          @RequestParam(required = false) String openingHours,
                                          @RequestParam(required = false) String about,
                                          @RequestParam(defaultValue = "false") boolean hasWifi,
                                          @RequestParam(defaultValue = "false") boolean hasOutlet,
                                          @RequestParam(defaultValue = "false") boolean hasAC,
                                          @RequestParam(defaultValue = "false") boolean isStudyFriendly,
                                          @RequestParam(defaultValue = "true") boolean isOpen,
                                          @RequestParam(required = false) MultipartFile image,
                                          HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Error: Admin only.");
        if (name.isBlank() || ownerName.isBlank()) return ResponseEntity.badRequest().body("Error: Cafe name and owner name are required.");
        if (!ownerEmail.contains("@")) return ResponseEntity.badRequest().body("Error: Enter a valid owner email.");
        if (!DistanceUtil.isValidCoordinate(lat, lon)) return ResponseEntity.badRequest().body("Error: Invalid latitude or longitude.");

        String cleanName = name.trim();
        for (Cafe existing : cafeRepository.findAll()) {
            if (existing.name.equalsIgnoreCase(cleanName)) {
                return ResponseEntity.status(409).body("Error: A cafe with this name already exists.");
            }
        }

        String imageUrl;
        try {
            imageUrl = saveImage(image);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error: Could not save the image.");
        }

        // New cafes start with NO rating and NO reviews; real ratings come from users.
        Cafe c = new Cafe(cleanName, lat, lon, hasWifi, hasOutlet, imageUrl, 0.0, isOpen, 0,
            (about == null || about.isBlank()) ? "No description provided." : about.trim());
        c.address = address == null ? null : address.trim();
        c.phone = phone == null ? null : phone.trim();
        c.openingHours = openingHours == null ? null : openingHours.trim();
        c.hasAC = hasAC;
        c.isStudyFriendly = isStudyFriendly;
        c.ownerName = ownerName.trim();
        c.ownerEmail = ownerEmail.trim();
        c.isVerified = true;                      // admin adds = approved, never pending
        cafeRepository.save(c);
        cafeIndexService.rebuild();
        return ResponseEntity.ok("Cafe added successfully.");
    }

    /** Saves the uploaded image to ./uploads and returns its URL path (or null if none). */
    private String saveImage(MultipartFile f) throws IOException {
        if (f == null || f.isEmpty()) return null;
        String type = f.getContentType();
        if (type == null || !type.startsWith("image/")) throw new IllegalArgumentException("Only image files are allowed.");
        if (f.getSize() > 5L * 1024 * 1024) throw new IllegalArgumentException("Image must be 5 MB or smaller.");
        String orig = f.getOriginalFilename() == null ? "" : f.getOriginalFilename().toLowerCase();
        String ext = orig.endsWith(".png") ? ".png" : orig.endsWith(".webp") ? ".webp" : orig.endsWith(".gif") ? ".gif" : ".jpg";
        Path dir = Path.of("uploads");
        Files.createDirectories(dir);
        String fileName = UUID.randomUUID() + ext;
        Files.copy(f.getInputStream(), dir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + fileName;
    }
}