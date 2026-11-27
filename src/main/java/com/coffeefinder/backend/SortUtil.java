package com.coffeefinder.backend;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Generic Quick Sort (random pivot, same partition scheme as your slides).
 * Use comparators that never return 0 for two different items (add an id tie-breaker),
 * because many equal keys slow Quick Sort down.
 */
public final class SortUtil {

    private static final Random RANDOM = new Random();

    private SortUtil() {}

    public static <T> void quickSort(List<T> list, Comparator<? super T> cmp) {
        if (list == null || list.size() < 2) return;
        quickSort(list, cmp, 0, list.size() - 1);
    }

    private static <T> void quickSort(List<T> list, Comparator<? super T> cmp, int low, int high) {
        if (low < high) {
            int p = partition(list, cmp, low, high);
            quickSort(list, cmp, low, p - 1);
            quickSort(list, cmp, p + 1, high);
        }
    }

    private static <T> int partition(List<T> list, Comparator<? super T> cmp, int low, int high) {
        int r = low + RANDOM.nextInt(high - low + 1);
        swap(list, r, high);
        T pivot = list.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (cmp.compare(list.get(j), pivot) < 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, high);
        return i + 1;
    }

    private static <T> void swap(List<T> list, int x, int y) {
        T t = list.get(x);
        list.set(x, list.get(y));
        list.set(y, t);
    }
}