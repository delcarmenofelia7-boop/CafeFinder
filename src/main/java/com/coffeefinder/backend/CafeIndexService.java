package com.coffeefinder.backend;

import org.springframework.stereotype.Service;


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
        index = CafeBST.buildBalanced(cafeRepository.findByIsVerifiedTrue());
    }
}