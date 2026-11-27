package com.coffeefinder.backend;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistanceUtilTest {

    @Test
    void samePointIsZero() {
        assertEquals(0.0, DistanceUtil.haversineKm(7.3, 125.7, 7.3, 125.7), 1e-9);
    }

    @Test
    void isSymmetric() {
        double ab = DistanceUtil.haversineKm(7.0707, 125.6087, 14.5995, 120.9842);
        double ba = DistanceUtil.haversineKm(14.5995, 120.9842, 7.0707, 125.6087);
        assertEquals(ab, ba, 1e-9);
    }

    @Test
    void davaoToManilaIsAbout975Km() {
        double km = DistanceUtil.haversineKm(7.0707, 125.6087, 14.5995, 120.9842);
        assertTrue(km > 960 && km < 990, "got " + km);
    }

    @Test
    void oneDegreeOfLatitudeIsAbout111Km() {
        assertEquals(111.19, DistanceUtil.haversineKm(0, 0, 1, 0), 0.05);
    }

    @Test
    void antipodalPointsDoNotProduceNaN() {
        double km = DistanceUtil.haversineKm(0, 0, 0, 180);
        assertFalse(Double.isNaN(km));
        assertEquals(Math.PI * DistanceUtil.EARTH_RADIUS_KM, km, 1e-6);
    }

    @Test
    void rejectsInvalidCoordinates() {
        assertThrows(IllegalArgumentException.class, () -> DistanceUtil.haversineKm(91, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> DistanceUtil.haversineKm(0, 181, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> DistanceUtil.haversineKm(Double.NaN, 0, 0, 0));
        assertFalse(DistanceUtil.isValidCoordinate(0, Double.POSITIVE_INFINITY));
    }

    @Test
    void formatsMetersAndKilometers() {
        assertEquals("350 m", DistanceUtil.format(0.35));
        assertEquals("1.25 km", DistanceUtil.format(1.25));
    }
}