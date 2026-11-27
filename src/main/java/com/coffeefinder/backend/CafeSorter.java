package com.coffeefinder.backend;

import java.util.Comparator;
import java.util.List;

/** Kept so existing calls still work; the real algorithm now lives in SortUtil. */
public class CafeSorter {
    public static void quickSort(List<Cafe> cafes, Comparator<Cafe> cmp) {
        SortUtil.quickSort(cafes, cmp);
    }
}