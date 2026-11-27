package com.coffeefinder.backend;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Public, read-only menu for approved cafes. */
@RestController
@RequestMapping("/api/cafes/{cafeId}/menu")
public class MenuController {

    private final CafeRepository cafeRepository;
    private final MenuItemRepository menuItemRepository;

    public MenuController(CafeRepository cafeRepository, MenuItemRepository menuItemRepository) {
        this.cafeRepository = cafeRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @GetMapping
    public ResponseEntity<?> list(@PathVariable Long cafeId) {
        if (!cafeRepository.existsByIdAndIsVerifiedTrue(cafeId)) {
            return ResponseEntity.status(404).body("Error: Cafe not found.");
        }
        return ResponseEntity.ok(menuItemRepository.findByCafeId(cafeId));
    }
}