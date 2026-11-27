package com.coffeefinder.backend;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api")
public class CoFFeController {

    private static final String DEFAULT_IMAGE =
        "https://images.unsplash.com/photo-1554118811-1e0d58224f24?w=400&q=80";

    private final CafeRepository cafeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CafeIndexService cafeIndexService;

    public CoFFeController(CafeRepository cafeRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           CafeIndexService cafeIndexService) {
        this.cafeIndexService = cafeIndexService;
        this.cafeRepository = cafeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private CafeBST index() {
        return cafeIndexService.get();
    }

    private void rebuildIndex() {
        cafeIndexService.rebuild();
    }

    private void applyDistances(List<Cafe> cafes, double lat, double lon) {
        for (Cafe c : cafes) {
            c.distance = DistanceUtil.haversineKm(lat, lon, c.lat, c.lon);
        }
    }

    // Kept so the algorithm can be cited in the report — not used on the hot path.
    @SuppressWarnings("unused")
    private void insertionSortByDistance(List<Cafe> cafes) {
        int n = cafes.size();
        for (int i = 1; i < n; ++i) {
            Cafe key = cafes.get(i);
            int j = i - 1;
            while (j >= 0 && cafes.get(j).distance > key.distance) {
                cafes.set(j + 1, cafes.get(j));
                j = j - 1;
            }
            cafes.set(j + 1, key);
        }
    }

    // --- CAFE ENDPOINTS (public: verified only) ---

    @GetMapping("/cafes")
    public ResponseEntity<?> getNearbyCafes(@RequestParam double lat,
                                            @RequestParam double lon,
                                            @RequestParam(defaultValue = "distance") String sortBy) {
        if (!DistanceUtil.isValidCoordinate(lat, lon)) {
            return ResponseEntity.badRequest().body("Error: Invalid coordinates.");
        }
        List<Cafe> cafes = cafeRepository.findByIsVerifiedTrue();
        applyDistances(cafes, lat, lon);

        switch (sortBy.toLowerCase()) {
            case "rating":
                CafeSorter.quickSort(cafes, (a, b) -> {
                    int c = Double.compare(b.rating, a.rating);
                    return c != 0 ? c : Long.compare(a.id, b.id);
                });
                break;
            case "reviews":
                CafeSorter.quickSort(cafes, (a, b) -> {
                    int c = Integer.compare(b.reviewCount, a.reviewCount);
                    return c != 0 ? c : Long.compare(a.id, b.id);
                });
                break;
            case "name":
                CafeSorter.quickSort(cafes, (a, b) -> {
                    int c = a.name.compareToIgnoreCase(b.name);
                    return c != 0 ? c : Long.compare(a.id, b.id);
                });
                break;
            default:
                CafeSorter.quickSort(cafes, (a, b) -> {
                    int c = Double.compare(a.distance, b.distance);
                    return c != 0 ? c : Long.compare(a.id, b.id);
                });
        }
            return ResponseEntity.ok(cafes);
    }

    @GetMapping("/cafes/nearby")
    public ResponseEntity<?> getCafesWithinRadius(@RequestParam double latitude,
                                                  @RequestParam double longitude,
                                                  @RequestParam(defaultValue = "5") double radius) {
        if (!DistanceUtil.isValidCoordinate(latitude, longitude)) {
            return ResponseEntity.badRequest().body("Error: Invalid coordinates.");
        }
        if (Double.isNaN(radius) || radius <= 0 || radius > 100) {
            return ResponseEntity.badRequest().body("Error: radius must be between 0 and 100 km.");
        }

        double dLat = radius / 111.0;
        double cosLat = Math.max(Math.cos(Math.toRadians(latitude)), 0.01);
        double dLon = radius / (111.0 * cosLat);

        List<Cafe> candidates = cafeRepository.findByLatBetweenAndLonBetween(
            latitude - dLat, latitude + dLat, longitude - dLon, longitude + dLon);

        List<Cafe> results = new ArrayList<>();
        for (Cafe c : candidates) {
            if (!c.isVerified) continue;                  // exclude unapproved
            c.distance = DistanceUtil.haversineKm(latitude, longitude, c.lat, c.lon);
            if (c.distance <= radius) results.add(c);
        }
        CafeSorter.quickSort(results, (a, b) -> {
            int c = Double.compare(a.distance, b.distance);
            return c != 0 ? c : Long.compare(a.id, b.id);
        });
        return ResponseEntity.ok(results.subList(0, Math.min(50, results.size())));
    }

    @GetMapping("/cafes/{id}")
    public ResponseEntity<Cafe> getCafe(@PathVariable Long id) {
        return cafeRepository.findByIdAndIsVerifiedTrue(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cafes/{id}/distance")
    public ResponseEntity<?> getDistance(@PathVariable Long id,
                                         @RequestParam double latitude,
                                         @RequestParam double longitude) {
        if (!DistanceUtil.isValidCoordinate(latitude, longitude)) {
            return ResponseEntity.badRequest().body("Error: Invalid coordinates.");
        }
        Optional<Cafe> cafeOpt = cafeRepository.findByIdAndIsVerifiedTrue(id);
        if (cafeOpt.isEmpty()) return ResponseEntity.notFound().build();

        Cafe c = cafeOpt.get();
        double km = DistanceUtil.haversineKm(latitude, longitude, c.lat, c.lon);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("cafeId", c.id);
        body.put("cafeName", c.name);
        body.put("label", "Direct Distance");
        body.put("kilometers", Math.round(km * 1000.0) / 1000.0);
        body.put("display", DistanceUtil.format(km));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/cafe")
    public ResponseEntity<Cafe> getCafeByName(@RequestParam String name) {
        Cafe found = index().search(name);          // BST holds verified-only
        if (found == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(found);
    }

    @GetMapping("/search")
    public List<Cafe> searchCafe(@RequestParam String name) {
        List<Cafe> results = index().searchByPrefix(name);
        if (!results.isEmpty()) return results;

        String q = name.toLowerCase();
        for (Cafe c : index().inorder()) {
            if (c.name.toLowerCase().contains(q)) results.add(c);
        }
        return results;
    }

    // --- OWNER-SUBMITTED CAFE CREATION ---

    @PostMapping("/add")
    public ResponseEntity<String> addCafe(@RequestBody Cafe newCafe, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        String role  = (String) session.getAttribute("userRole");

        if (email == null) {
            return ResponseEntity.status(401).body("Error: Please log in.");
        }
        if (!"CAFE_OWNER".equals(role) && !"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body("Error: Only cafe owners can add cafes.");
        }

        if (newCafe.name == null || newCafe.name.isBlank()) {
            return ResponseEntity.badRequest().body("Error: Cafe name is required.");
        }
        if (!DistanceUtil.isValidCoordinate(newCafe.lat, newCafe.lon)) {
            return ResponseEntity.badRequest().body("Error: Invalid latitude or longitude.");
        }
        if (index().search(newCafe.name.trim()) != null) {
            return ResponseEntity.status(409).body("Error: A cafe with this name already exists.");
        }

        newCafe.id = null;
        newCafe.name = newCafe.name.trim();
        // Never trust the client for these two fields
        newCafe.ownerEmail = email;
        newCafe.isVerified = "ADMIN".equals(role);  // admins auto-approve; owners go to pending

        if (newCafe.imageUrl == null || newCafe.imageUrl.isBlank()) newCafe.imageUrl = DEFAULT_IMAGE;
        if (newCafe.rating < 0) newCafe.rating = 0.0;
        if (newCafe.rating > 5) newCafe.rating = 5.0;
        if (newCafe.reviewCount < 0) newCafe.reviewCount = 0;
        if (newCafe.about == null) newCafe.about = "No description provided.";
        if (newCafe.category == null || newCafe.category.isBlank()) newCafe.category = "Coffee Shop";

        cafeRepository.save(newCafe);
        rebuildIndex();

        String msg = newCafe.isVerified
            ? "Cafe added and verified."
            : "Cafe submitted for admin approval.";
        return ResponseEntity.ok(msg);
    }

    // --- AUTH ENDPOINTS ---

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody User newUser) {
        if (newUser.name == null || newUser.email == null || newUser.password == null) {
            return ResponseEntity.badRequest().body("Error: Missing required fields.");
        }
        if (userRepository.findByEmail(newUser.email).isPresent()) {
            return ResponseEntity.status(409).body("Error: Email already exists!");
        }
        newUser.password = passwordEncoder.encode(newUser.password);
        // Never accept a role from the client — every public signup is a customer
        newUser.role = "CUSTOMER";
        userRepository.save(newUser);
        return ResponseEntity.ok("Success: Account created!");
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody User loginRequest, HttpSession session) {
        Optional<User> userOpt = userRepository.findByEmail(loginRequest.email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(loginRequest.password, user.password)) {
                session.setAttribute("userEmail", user.email);
                session.setAttribute("userRole", user.role);
                session.setAttribute("userName", user.name);
                return ResponseEntity.ok("Success: Logged in!");
            }
        }
        return ResponseEntity.status(401).body("Error: Invalid email or password.");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok("Logged out");
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        String role  = (String) session.getAttribute("userRole");
        String name  = (String) session.getAttribute("userName");

        if (email != null) {
            return ResponseEntity.ok(Map.of(
                "email", email,
                "role", role != null ? role : "CUSTOMER",
                "name", name != null ? name : "User"
            ));
        }
        return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
    }
}