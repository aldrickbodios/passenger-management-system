package algorithms;

import java.util.Comparator;

/**
 * Provides Sequential Search, Iterative Binary Search, and Recursive Binary Search
 * for querying TimetableRecord, Route, or Stop arrays.
 */
public class SearchingEngine {

    private SearchingEngine() {
        // Utility class
    }

    /**
     * Sequential (Linear) Search for unsorted or partially filtered arrays.
     * Time: O(1) best, O(n) average/worst | Space: O(1)
     *
     * @return 0-based index of matching element, or -1 if not found
     */
    public static <T> int sequentialSearch(T[] array, T target, Comparator<T> comparator) {
        validateInputs(array, target, comparator);
        for (int i = 0; i < array.length; i++) {
            if (comparator.compare(array[i], target) == 0) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Iterative Binary Search (requires array to be pre-sorted by comparator).
     * Time: O(1) best, O(log n) average/worst | Space: O(1)
     *
     * @return 0-based index of matching element, or -1 if not found
     */
    public static <T> int iterativeBinarySearch(T[] array, T target, Comparator<T> comparator) {
        validateInputs(array, target, comparator);
        int low = 0;
        int high = array.length - 1;

        while (low <= high) {
            int mid = low + ((high - low) >>> 1);
            int cmp = comparator.compare(array[mid], target);

            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Recursive Binary Search (requires array to be pre-sorted by comparator).
     * Time: O(1) best, O(log n) average/worst | Space: O(log n) recursion stack
     *
     * @return 0-based index of matching element, or -1 if not found
     */
    public static <T> int recursiveBinarySearch(T[] array, T target, Comparator<T> comparator) {
        validateInputs(array, target, comparator);
        return recursiveBinaryHelper(array, target, 0, array.length - 1, comparator);
    }

    private static <T> int recursiveBinaryHelper(T[] array, T target, int low, int high, Comparator<T> comparator) {
        if (low > high) {
            return -1;
        }
        int mid = low + ((high - low) >>> 1);
        int cmp = comparator.compare(array[mid], target);

        if (cmp == 0) {
            return mid;
        } else if (cmp < 0) {
            return recursiveBinaryHelper(array, target, mid + 1, high, comparator);
        } else {
            return recursiveBinaryHelper(array, target, low, mid - 1, comparator);
        }
    }

    private static <T> void validateInputs(T[] array, T target, Comparator<T> comparator) {
        if (array == null || target == null || comparator == null) {
            throw new IllegalArgumentException("Array, target, and comparator cannot be null.");
        }
    }
}
