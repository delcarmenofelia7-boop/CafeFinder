package com.coffeefinder.backend;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CafeBSTTest {

    private Cafe cafe(String name) {
        return new Cafe(name, 7.0, 125.0, true, true, null, 4, true, 0, "");
    }

    private List<Cafe> sample() {
        return List.of(cafe("Bean There"), cafe("Brew Haus"), cafe("Kapehan"), cafe("Aroma"), cafe("Mocha Corner"));
    }

    @Test
    void searchIsCaseInsensitive() {
        CafeBST t = CafeBST.buildBalanced(sample());
        assertNotNull(t.search("KAPEHAN"));
        assertNull(t.search("nope"));
    }

    @Test
    void prefixSearchReturnsAlphabeticalMatches() {
        CafeBST t = CafeBST.buildBalanced(sample());
        List<Cafe> r = t.searchByPrefix("b");
        assertEquals(List.of("Bean There", "Brew Haus"), r.stream().map(c -> c.name).toList());
    }

    @Test
    void inorderIsSorted() {
        CafeBST t = CafeBST.buildBalanced(sample());
        List<String> names = t.inorder().stream().map(c -> c.name.toLowerCase()).toList();
        List<String> sorted = new ArrayList<>(names);
        Collections.sort(sorted);
        assertEquals(sorted, names);
    }

    @Test
    void balancedBuildKeepsHeightLogarithmic() {
        List<Cafe> many = new ArrayList<>();
        for (int i = 0; i < 1000; i++) many.add(cafe(String.format("cafe%04d", i))); // already sorted input
        CafeBST t = CafeBST.buildBalanced(many);
        assertEquals(1000, t.size());
        assertTrue(t.height() <= 11, "height " + t.height());
    }

    @Test
    void duplicateNameReplacesInsteadOfGrowing() {
        CafeBST t = new CafeBST();
        t.insert(cafe("Same"));
        t.insert(cafe("same"));
        assertEquals(1, t.size());
    }
}