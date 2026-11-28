package com.coffeefinder.backend;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

/** Admin-only menu management (there is no owner login anymore). */
@RestController
@RequestMapping("/api/admin")
public class AdminMenuController {

    private final CafeRepository cafeRepository;
    private final MenuItemRepository menuItemRepository;

    public AdminMenuController(CafeRepository cafeRepository, MenuItemRepository menuItemRepository) {
        this.cafeRepository = cafeRepository;
        this.menuItemRepository = menuItemRepository;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping("/cafes/{cafeId}/menu")
    public ResponseEntity<?> getMenu(@PathVariable Long cafeId, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Access Denied");
        if (cafeRepository.findById(cafeId).isEmpty()) return ResponseEntity.status(404).body("Error: Cafe not found.");
        return ResponseEntity.ok(menuItemRepository.findByCafeId(cafeId));
    }

    @PostMapping("/cafes/{cafeId}/menu")
    public ResponseEntity<?> addMenuItem(@PathVariable Long cafeId, @RequestBody MenuItem item, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Access Denied");
        if (cafeRepository.findById(cafeId).isEmpty()) return ResponseEntity.status(404).body("Error: Cafe not found.");
        if (item.name == null || item.name.isBlank() || item.name.length() > 100) {
            return ResponseEntity.badRequest().body("Error: Item name is required (max 100 characters).");
        }
        if (Double.isNaN(item.price) || item.price < 0 || item.price > 100000) {
            return ResponseEntity.badRequest().body("Error: Price must be between 0 and 100000.");
        }
        item.id = null;
        item.cafeId = cafeId;
        item.name = item.name.trim();
        return ResponseEntity.status(201).body(menuItemRepository.save(item));
    }

    @DeleteMapping("/cafes/{cafeId}/menu/{itemId}")
    public ResponseEntity<?> deleteMenuItem(@PathVariable Long cafeId, @PathVariable Long itemId, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Access Denied");
        Optional<MenuItem> item = menuItemRepository.findById(itemId);
        if (item.isEmpty() || !cafeId.equals(item.get().cafeId)) {
            return ResponseEntity.status(404).body("Error: Menu item not found.");
        }
        menuItemRepository.delete(item.get());
        return ResponseEntity.ok(Map.of("status", "deleted", "itemId", itemId));
    }
}