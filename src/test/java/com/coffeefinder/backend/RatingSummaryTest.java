package com.coffeefinder.backend;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RatingSummaryTest {

    @Test
    void noReviewsGivesZeros() {
        RatingSummary s = RatingSummary.fromRatings(List.of());
        assertEquals(0.0, s.average());
        assertEquals(0, s.total());
        assertEquals(0, s.distribution().get(5));
    }

    @Test
    void averageAndDistribution() {
        RatingSummary s = RatingSummary.fromRatings(List.of(5, 4, 4));
        assertEquals(4.3, s.average());
        assertEquals(3, s.total());
        assertEquals(1, s.distribution().get(5));
        assertEquals(2, s.distribution().get(4));
        assertEquals(0, s.distribution().get(1));
    }

    @Test
    void invalidRatingsAreIgnored() {
        RatingSummary s = RatingSummary.fromRatings(Arrays.asList(5, 0, 6, null));
        assertEquals(1, s.total());
        assertEquals(5.0, s.average());
    }

    @Test
    void quickSortSortsAnyList() {
        List<Integer> nums = new ArrayList<>(List.of(5, 3, 9, 1, 7, 2, 8));
        SortUtil.quickSort(nums, Integer::compare);
        assertEquals(List.of(1, 2, 3, 5, 7, 8, 9), nums);
    }
}