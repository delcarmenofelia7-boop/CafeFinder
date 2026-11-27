package com.coffeefinder.backend;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final CafeRepository cafeRepository;

    public FavoriteController(FavoriteRepository favoriteRepository, CafeRepository cafeRepository) {
        this.favoriteRepository = favoriteRepository;
        this.cafeRepository = cafeRepository;
    }

    @GetMapping
    public ResponseEntity<?> getMyFavorites(HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) return ResponseEntity.status(401).body("Error: Not logged in");
        return ResponseEntity.ok(favoriteRepository.findByUserEmail(email));
    }

    @PostMapping("/{cafeId}")
    public ResponseEntity<?> toggleFavorite(@PathVariable Long cafeId, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) return ResponseEntity.status(401).body("Error: Not logged in");

        // Prevent junk favorites on non-existent cafes
        if (!cafeRepository.existsByIdAndIsVerifiedTrue(cafeId)) {   // was existsById(cafeId)
            return ResponseEntity.status(404).body(Map.of("error", "Cafe not found"));
        }

        var existing = favoriteRepository.findByUserEmailAndCafeId(email, cafeId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return ResponseEntity.ok(Map.of("status", "removed"));
        }
        favoriteRepository.save(new Favorite(email, cafeId));
        return ResponseEntity.ok(Map.of("status", "added"));
    }
}