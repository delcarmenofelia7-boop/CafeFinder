package com.coffeefinder.backend;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CafeRepository cafeRepository;
    private final CafeIndexService cafeIndexService;
    private final FavoriteRepository favoriteRepository;
private final MenuItemRepository menuItemRepository;               // NEW

public AdminController(CafeRepository cafeRepository,
                       CafeIndexService cafeIndexService,
                       FavoriteRepository favoriteRepository,
                       MenuItemRepository menuItemRepository) {   // NEW parameter
    this.cafeRepository = cafeRepository;
    this.cafeIndexService = cafeIndexService;
    this.favoriteRepository = favoriteRepository;
    this.menuItemRepository = menuItemRepository;                  // NEW
}

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping("/pending-cafes")
    public ResponseEntity<?> pendingCafes(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Access Denied");
        List<Cafe> pending = cafeRepository.findByIsVerifiedFalse();
        return ResponseEntity.ok(pending);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Access Denied");
        long total    = cafeRepository.count();
        long pending  = cafeRepository.findByIsVerifiedFalse().size();
        long verified = total - pending;
        return ResponseEntity.ok(Map.of(
            "totalCafes", total,
            "pendingCafes", pending,
            "verifiedCafes", verified
        ));
    }

    @PostMapping("/cafes/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Access Denied");
        return cafeRepository.findById(id).map(c -> {
            if (c.isVerified) {
                return ResponseEntity.ok(Map.of("status", "already-verified", "cafeId", c.id));
            }
            c.isVerified = true;
            cafeRepository.save(c);
            cafeIndexService.rebuild();
            return ResponseEntity.ok(Map.of("status", "approved", "cafeId", c.id, "name", c.name));
        }).orElse(ResponseEntity.status(404).body(Map.of("error", "Cafe not found")));
    }

    @DeleteMapping("/cafes/{id}")
    public ResponseEntity<?> reject(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Access Denied");
        return cafeRepository.findById(id).map(c -> {
            if (c.isVerified) {
                return ResponseEntity.status(409).body(Map.of(
                    "error", "Cannot reject an already-approved cafe. It has gone live."));
            }
            // Remove any favourites that pointed to this cafe
            favoriteRepository.deleteByCafeId(id);
            menuItemRepository.deleteByCafeId(id); 
            cafeRepository.deleteById(id);
            cafeIndexService.rebuild();
            return ResponseEntity.ok(Map.of("status", "rejected", "cafeId", id, "name", c.name));
        }).orElse(ResponseEntity.status(404).body(Map.of("error", "Cafe not found")));
    }
}