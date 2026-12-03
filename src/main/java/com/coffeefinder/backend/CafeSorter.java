package com.coffeefinder.backend;

import java.util.Comparator;
import java.util.List;

public class CafeSorter {
    public static void quickSort(List<Cafe> cafes, Comparator<Cafe> cmp) {
        SortUtil.quickSort(cafes, cmp);
    }
}