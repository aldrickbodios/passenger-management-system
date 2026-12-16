package benchmark;

import algorithms.SearchingEngine;
import algorithms.SortingEngine;
import model.TimetableRecord;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

/**
 * Empirical performance benchmarking harness using System.nanoTime().
 * Evaluates SortingEngine (5 algorithms) and SearchingEngine (3 algorithms)
 * across small, medium, and large TimetableRecord datasets.
 */
public class BenchmarkHarness {

    private static final int[] DATASET_SIZES = {100, 1_000, 10_000};
    private static final int SEARCH_TRIALS = 1_000;
    private static final long RANDOM_SEED = 42L;

    private static final Comparator<TimetableRecord> BY_DEPARTURE_AND_ID = (a, b) -> {
        int timeCmp = Integer.compare(a.getDepartureMinutes(), b.getDepartureMinutes());
        if (timeCmp != 0) {
            return timeCmp;
        }
        return a.getScheduleId().compareTo(b.getScheduleId());
    };

    public static void main(String[] args) {
        runAllBenchmarks();
    }

    public static void runAllBenchmarks() {
        System.out.println("====================================================================================");
        System.out.println("                 TRANSIT SIMULATOR - ALGORITHM BENCHMARK HARNESS                    ");
        System.out.println("====================================================================================");

        warmUpJvm();
        benchmarkSortingAlgorithms();
        System.out.println();
        benchmarkSearchingAlgorithms();

        System.out.println("====================================================================================");
    }

    /**
     * Runs a quick warm-up pass so JIT compilation does not skew the first timed measurement.
     */
    private static void warmUpJvm() {
        TimetableRecord[] warmup = generateRandomTimetable(200, RANDOM_SEED);
        SortingEngine.mergeSort(Arrays.copyOf(warmup, warmup.length), BY_DEPARTURE_AND_ID);
        SortingEngine.quickSort(Arrays.copyOf(warmup, warmup.length), BY_DEPARTURE_AND_ID);
        SortingEngine.insertionSort(Arrays.copyOf(warmup, warmup.length), BY_DEPARTURE_AND_ID);
    }

    // --- 1. Sorting Benchmarks ---

    public static void benchmarkSortingAlgorithms() {
        System.out.println("\n[1] SORTING ALGORITHMS BENCHMARK (Random TimetableRecord Arrays, Time in ms)");
        System.out.println("------------------------------------------------------------------------------------");
        System.out.printf("%-10s | %-12s | %-12s | %-12s | %-12s | %-12s%n",
                "Size (n)", "Bubble (ms)", "Select (ms)", "Insert (ms)", "Merge (ms)", "Quick (ms)");
        System.out.println("------------------------------------------------------------------------------------");

        for (int n : DATASET_SIZES) {
            TimetableRecord[] baseData = generateRandomTimetable(n, RANDOM_SEED);

            double bubbleMs = timeSort(() -> SortingEngine.bubbleSort(Arrays.copyOf(baseData, n), BY_DEPARTURE_AND_ID));
            double selectMs = timeSort(() -> SortingEngine.selectionSort(Arrays.copyOf(baseData, n), BY_DEPARTURE_AND_ID));
            double insertMs = timeSort(() -> SortingEngine.insertionSort(Arrays.copyOf(baseData, n), BY_DEPARTURE_AND_ID));
            double mergeMs  = timeSort(() -> SortingEngine.mergeSort(Arrays.copyOf(baseData, n), BY_DEPARTURE_AND_ID));
            double quickMs  = timeSort(() -> SortingEngine.quickSort(Arrays.copyOf(baseData, n), BY_DEPARTURE_AND_ID));

            System.out.printf("%-10d | %-12.4f | %-12.4f | %-12.4f | %-12.4f | %-12.4f%n",
                    n, bubbleMs, selectMs, insertMs, mergeMs, quickMs);
        }
        System.out.println("------------------------------------------------------------------------------------");
        System.out.println("Theoretical: Bubble/Selection/Insertion = O(n^2) | Merge/Quick = O(n log n)");
    }

    private static double timeSort(Runnable sortTask) {
        long start = System.nanoTime();
        sortTask.run();
        long elapsedNanos = System.nanoTime() - start;
        return elapsedNanos / 1_000_000.0;
    }

    // --- 2. Searching Benchmarks ---

    public static void benchmarkSearchingAlgorithms() {
        System.out.printf("\n[2] SEARCHING ALGORITHMS BENCHMARK (Avg of %,d Lookups on Sorted Array, Time in us)%n",
                SEARCH_TRIALS);
        System.out.println("------------------------------------------------------------------------------------");
        System.out.printf("%-10s | %-20s | %-22s | %-22s%n",
                "Size (n)", "Sequential (us)", "Iterative Binary (us)", "Recursive Binary (us)");
        System.out.println("------------------------------------------------------------------------------------");

        Random rng = new Random(RANDOM_SEED);

        for (int n : DATASET_SIZES) {
            TimetableRecord[] sortedData = generateRandomTimetable(n, RANDOM_SEED);
            SortingEngine.mergeSort(sortedData, BY_DEPARTURE_AND_ID);

            // Pick a mix of existing targets and non-existent targets (worst-case misses)
            TimetableRecord[] targets = new TimetableRecord[SEARCH_TRIALS];
            for (int t = 0; t < SEARCH_TRIALS; t++) {
                if (t % 2 == 0) {
                    targets[t] = sortedData[rng.nextInt(n)];
                } else {
                    targets[t] = new TimetableRecord("SCH-MISS", "RTE-99", "STP-99", "Nowhere", 1439, 10);
                }
            }

            long seqStart = System.nanoTime();
            for (TimetableRecord target : targets) {
                SearchingEngine.sequentialSearch(sortedData, target, BY_DEPARTURE_AND_ID);
            }
            double seqAvgMicros = (System.nanoTime() - seqStart) / (SEARCH_TRIALS * 1_000.0);

            long iterBinStart = System.nanoTime();
            for (TimetableRecord target : targets) {
                SearchingEngine.iterativeBinarySearch(sortedData, target, BY_DEPARTURE_AND_ID);
            }
            double iterBinAvgMicros = (System.nanoTime() - iterBinStart) / (SEARCH_TRIALS * 1_000.0);

            long recBinStart = System.nanoTime();
            for (TimetableRecord target : targets) {
                SearchingEngine.recursiveBinarySearch(sortedData, target, BY_DEPARTURE_AND_ID);
            }
            double recBinAvgMicros = (System.nanoTime() - recBinStart) / (SEARCH_TRIALS * 1_000.0);

            System.out.printf("%-10d | %-20.4f | %-22.4f | %-22.4f%n",
                    n, seqAvgMicros, iterBinAvgMicros, recBinAvgMicros);
        }
        System.out.println("------------------------------------------------------------------------------------");
        System.out.println("Theoretical: Sequential = O(n) | Iterative & Recursive Binary = O(log n)");
    }

    // --- Synthetic Data Generator ---

    public static TimetableRecord[] generateRandomTimetable(int count, long seed) {
        Random rng = new Random(seed);
        TimetableRecord[] records = new TimetableRecord[count];
        String[] destinations = {"IT Park", "Ayala Center", "SM City", "Fuente Osmena", "Mactan Airport"};

        for (int i = 0; i < count; i++) {
            String scheduleId = String.format("SCH-%05d", i + 1);
            String routeCode = String.format("RTE-%02d", rng.nextInt(20) + 1);
            String stopCode = String.format("STP-%02d", rng.nextInt(15) + 1);
            String dest = destinations[rng.nextInt(destinations.length)];
            int departureMinutes = rng.nextInt(1440);
            int durationMinutes = 10 + rng.nextInt(50);

            records[i] = new TimetableRecord(scheduleId, routeCode, stopCode, dest, departureMinutes, durationMinutes);
        }
        return records;
    }
}
