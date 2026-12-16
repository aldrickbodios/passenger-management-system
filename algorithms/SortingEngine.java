package algorithms;

import java.util.Comparator;

/**
 * Provides five classic comparison-based sorting algorithms for arrays
 * using custom Comparators (e.g., sorting TimetableRecord by time, duration, or route code).
 */
public class SortingEngine {

    private SortingEngine() {
        // Utility class
    }

    /**
     * Bubble Sort (with early-exit optimization if already sorted).
     * Time: O(n) best, O(n^2) average/worst | Space: O(1)
     */
    public static <T> void bubbleSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (comparator.compare(array[j], array[j + 1]) > 0) {
                    swap(array, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    /**
     * Selection Sort.
     * Time: O(n^2) best/average/worst | Space: O(1)
     */
    public static <T> void selectionSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (comparator.compare(array[j], array[minIndex]) < 0) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                swap(array, i, minIndex);
            }
        }
    }

    /**
     * Insertion Sort.
     * Time: O(n) best, O(n^2) average/worst | Space: O(1)
     */
    public static <T> void insertionSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        int n = array.length;
        for (int i = 1; i < n; i++) {
            T key = array[i];
            int j = i - 1;
            while (j >= 0 && comparator.compare(array[j], key) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = key;
        }
    }

    /**
     * Merge Sort (Divide and Conquer, stable).
     * Time: O(n log n) best/average/worst | Space: O(n)
     */
    @SuppressWarnings("unchecked")
    public static <T> void mergeSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        if (array.length < 2) {
            return;
        }
        T[] temp = (T[]) new Object[array.length];
        mergeSortHelper(array, temp, 0, array.length - 1, comparator);
    }

    private static <T> void mergeSortHelper(T[] array, T[] temp, int left, int right, Comparator<T> comparator) {
        if (left >= right) {
            return;
        }
        int mid = left + ((right - left) >>> 1);
        mergeSortHelper(array, temp, left, mid, comparator);
        mergeSortHelper(array, temp, mid + 1, right, comparator);
        merge(array, temp, left, mid, right, comparator);
    }

    private static <T> void merge(T[] array, T[] temp, int left, int mid, int right, Comparator<T> comparator) {
        System.arraycopy(array, left, temp, left, right - left + 1);

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (comparator.compare(temp[i], temp[j]) <= 0) {
                array[k++] = temp[i++];
            } else {
                array[k++] = temp[j++];
            }
        }
        while (i <= mid) {
            array[k++] = temp[i++];
        }
    }

    /**
     * Quick Sort (Median-of-Three pivot selection to avoid O(n^2) on sorted inputs).
     * Time: O(n log n) best/average, O(n^2) worst | Space: O(log n) stack
     */
    public static <T> void quickSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        if (array.length < 2) {
            return;
        }
        quickSortHelper(array, 0, array.length - 1, comparator);
    }

    private static <T> void quickSortHelper(T[] array, int low, int high, Comparator<T> comparator) {
        if (low < high) {
            int pivotIndex = partition(array, low, high, comparator);
            quickSortHelper(array, low, pivotIndex - 1, comparator);
            quickSortHelper(array, pivotIndex + 1, high, comparator);
        }
    }

    private static <T> int partition(T[] array, int low, int high, Comparator<T> comparator) {
        // Median-of-three pivot selection
        int mid = low + ((high - low) >>> 1);
        if (comparator.compare(array[mid], array[low]) < 0) swap(array, low, mid);
        if (comparator.compare(array[high], array[low]) < 0) swap(array, low, high);
        if (comparator.compare(array[mid], array[high]) < 0) swap(array, mid, high);

        T pivot = array[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (comparator.compare(array[j], pivot) <= 0) {
                i++;
                swap(array, i, j);
            }
        }
        swap(array, i + 1, high);
        return i + 1;
    }

    private static <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }

    private static <T> void validateInputs(T[] array, Comparator<T> comparator) {
        if (array == null || comparator == null) {
            throw new IllegalArgumentException("Array and comparator cannot be null.");
        }
    }
}
