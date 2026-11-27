package com.coffeefinder.backend;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Average, total and 5-to-1 star distribution, calculated from real review ratings only. */
public record RatingSummary(double average, int total, Map<Integer, Integer> distribution) {

    public static RatingSummary fromRatings(List<Integer> ratings) {
        Map<Integer, Integer> dist = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) dist.put(star, 0);

        int sum = 0, total = 0;
        for (Integer r : ratings) {
            if (r == null || r < 1 || r > 5) continue;
            dist.merge(r, 1, Integer::sum);
            sum += r;
            total++;
        }
        double average = total == 0 ? 0.0 : Math.round(sum * 10.0 / total) / 10.0; // one decimal
        return new RatingSummary(average, total, dist);
    }
}