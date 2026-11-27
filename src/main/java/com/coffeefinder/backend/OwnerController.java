package com.coffeefinder.backend;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/owner")
public class OwnerController {

    private final CafeRepository cafeRepository;
    private final MenuItemRepository menuItemRepository;

    public OwnerController(CafeRepository cafeRepository, MenuItemRepository menuItemRepository) {
        this.cafeRepository = cafeRepository;
        this.menuItemRepository = menuItemRepository;
    }

    private boolean isOwner(HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        return "CAFE_OWNER".equals(role) || "ADMIN".equals(role);
    }

    /** Owners may only touch their own cafes; admins may touch any. */
    private boolean canManage(Cafe cafe, HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("userRole"))) return true;
        String email = (String) session.getAttribute("userEmail");
        return email != null && email.equals(cafe.ownerEmail);
    }

    @GetMapping("/my-cafes")
    public ResponseEntity<?> getMyCafes(HttpSession session) {
        if (!isOwner(session)) return ResponseEntity.status(403).body("Access Denied");
        String email = (String) session.getAttribute("userEmail");
        List<Cafe> myCafes = cafeRepository.findByOwnerEmail(email);
        return ResponseEntity.ok(myCafes);
    }

    @GetMapping("/cafes/{cafeId}/menu")
    public ResponseEntity<?> getMenu(@PathVariable Long cafeId, HttpSession session) {
        if (!isOwner(session)) return ResponseEntity.status(403).body("Access Denied");
        Optional<Cafe> cafe = cafeRepository.findById(cafeId);
        if (cafe.isEmpty()) return ResponseEntity.status(404).body("Error: Cafe not found.");
        if (!canManage(cafe.get(), session)) return ResponseEntity.status(403).body("Access Denied");
        return ResponseEntity.ok(menuItemRepository.findByCafeId(cafeId));
    }

    @PostMapping("/cafes/{cafeId}/menu")
    public ResponseEntity<?> addMenuItem(@PathVariable Long cafeId, @RequestBody MenuItem item, HttpSession session) {
        if (!isOwner(session)) return ResponseEntity.status(403).body("Access Denied");

        Optional<Cafe> cafe = cafeRepository.findById(cafeId);
        if (cafe.isEmpty()) return ResponseEntity.status(404).body("Error: Cafe not found.");
        if (!canManage(cafe.get(), session)) {
            return ResponseEntity.status(403).body("Error: You can only edit the menu of your own cafe.");
        }
        if (item.name == null || item.name.isBlank() || item.name.length() > 100) {
            return ResponseEntity.badRequest().body("Error: Item name is required (max 100 characters).");
        }
        if (Double.isNaN(item.price) || item.price < 0 || item.price > 100000) {
            return ResponseEntity.badRequest().body("Error: Price must be between 0 and 100000.");
        }

        item.id = null;               // never let the client pick the id
        item.cafeId = cafeId;
        item.name = item.name.trim();
        MenuItem saved = menuItemRepository.save(item);
        return ResponseEntity.status(201).body(saved);
    }

    @DeleteMapping("/cafes/{cafeId}/menu/{itemId}")
    public ResponseEntity<?> deleteMenuItem(@PathVariable Long cafeId, @PathVariable Long itemId, HttpSession session) {
        if (!isOwner(session)) return ResponseEntity.status(403).body("Access Denied");
        Optional<Cafe> cafe = cafeRepository.findById(cafeId);
        if (cafe.isEmpty()) return ResponseEntity.status(404).body("Error: Cafe not found.");
        if (!canManage(cafe.get(), session)) return ResponseEntity.status(403).body("Access Denied");

        Optional<MenuItem> item = menuItemRepository.findById(itemId);
        if (item.isEmpty() || !cafeId.equals(item.get().cafeId)) {
            return ResponseEntity.status(404).body("Error: Menu item not found.");
        }
        menuItemRepository.delete(item.get());
        return ResponseEntity.ok(Map.of("status", "deleted", "itemId", itemId));
    }
}