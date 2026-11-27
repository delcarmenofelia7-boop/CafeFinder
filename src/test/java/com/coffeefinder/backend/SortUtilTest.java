package com.coffeefinder.backend;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class SortUtilTest {

    @Test
    void sortsRandomIntegers() {
        Random r = new Random(42);
        List<Integer> data = new ArrayList<>();
        for (int i = 0; i < 2000; i++) data.add(r.nextInt(500));
        List<Integer> expected = new ArrayList<>(data);
        Collections.sort(expected);
        SortUtil.quickSort(data, Comparator.naturalOrder());
        assertEquals(expected, data);
    }

    @Test
    void handlesEmptySingleAndSorted() {
        List<Integer> empty = new ArrayList<>();
        SortUtil.quickSort(empty, Comparator.naturalOrder());
        assertTrue(empty.isEmpty());

        List<Integer> one = new ArrayList<>(List.of(5));
        SortUtil.quickSort(one, Comparator.naturalOrder());
        assertEquals(List.of(5), one);

        List<Integer> sorted = new ArrayList<>(List.of(1, 2, 3, 4, 5));
        SortUtil.quickSort(sorted, Comparator.naturalOrder());
        assertEquals(List.of(1, 2, 3, 4, 5), sorted);
    }

    @Test
    void sortsCafesByHaversineDistance() {
        double userLat = 7.3, userLon = 125.7;
        List<Cafe> cafes = new ArrayList<>();
        double[][] pts = {{7.33, 125.7}, {7.301, 125.7}, {7.4, 125.8}, {7.31, 125.69}};
        for (int i = 0; i < pts.length; i++) {
            Cafe c = new Cafe("C" + i, pts[i][0], pts[i][1], true, true, null, 4, true, 0, "");
            c.id = (long) i;
            c.distance = DistanceUtil.haversineKm(userLat, userLon, c.lat, c.lon);
            cafes.add(c);
        }
        SortUtil.quickSort(cafes, (a, b) -> Double.compare(a.distance, b.distance));
        for (int i = 1; i < cafes.size(); i++) {
            assertTrue(cafes.get(i - 1).distance <= cafes.get(i).distance);
        }
        assertEquals("C1", cafes.get(0).name);
    }
}