package com.coffeefinder.backend;

import org.springframework.stereotype.Service;

/**
 * Holds the BST index of APPROVED cafes by name. Rebuilt and swapped in whole
 * whenever verified cafe data changes, so readers never see a half-updated tree.
 */
@Service
public class CafeIndexService {

    private final CafeRepository cafeRepository;
    private volatile CafeBST index;

    public CafeIndexService(CafeRepository cafeRepository) {
        this.cafeRepository = cafeRepository;
    }

    public CafeBST get() {
        CafeBST i = index;
        if (i == null) {
            synchronized (this) {
                if (index == null) rebuild();
                i = index;
            }
        }
        return i;
    }

    public synchronized void rebuild() {
        // Only approved cafes are visible to customers via /api/search and /api/cafe
        index = CafeBST.buildBalanced(cafeRepository.findByIsVerifiedTrue());
    }
}