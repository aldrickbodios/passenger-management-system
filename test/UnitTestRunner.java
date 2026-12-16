package test;

import algorithms.GraphAlgorithms;
import algorithms.GraphAlgorithms.PathResult;
import algorithms.SearchingEngine;
import algorithms.SortingEngine;
import model.Passenger;
import model.Route;
import model.ServiceAlert;
import model.Stop;
import model.TimetableRecord;
import structures.BinarySearchTree;
import structures.MinHeap;
import structures.Queue;
import structures.Stack;
import structures.LinkedList;
import structures.TransitGraph;
import ui.SimulatorController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Self-contained unit test runner covering normal, boundary, and invalid cases
 * across custom data structures, TransitGraph, algorithms, and SimulatorController.
 */
public class UnitTestRunner {

    private static int passedCount = 0;
    private static int failedCount = 0;

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("              TRANSIT SIMULATOR - UNIT TEST SUITE                 ");
        System.out.println("==================================================================");

        testCustomStructures();
        testTransitGraph();
        testSortingAndSearching();
        testGraphAlgorithms();
        testSimulatorController();

        System.out.println("\n==================================================================");
        System.out.printf(" TEST SUMMARY: %d Passed | %d Failed | %d Total%n",
                passedCount, failedCount, passedCount + failedCount);
        System.out.println("==================================================================");

        if (failedCount > 0) {
            System.exit(1);
        }
    }

    // --- 1. Custom Data Structures ---

    private static void testCustomStructures() {
        System.out.println("\n[Suite 1] Custom Data Structures");

        // Normal: LinkedList FIFO/LIFO & iteration
        runTest("LinkedList addFirst, addLast, and removeFirst", () -> {
            LinkedList<String> list = new LinkedList<>();
            list.addLast("B");
            list.addFirst("A");
            list.addLast("C");
            assertEquals(3, list.size(), "Size should be 3");
            assertEquals("A", list.removeFirst(), "First element should be A");
            assertEquals("B", list.removeFirst(), "Second element should be B");
        });

        // Boundary & Invalid: Empty Stack and Queue
        runTest("CustomStack LIFO order and empty pop exception", () -> {
            Stack<Integer> stack = new Stack<>();
            stack.push(10);
            stack.push(20);
            assertEquals(20, stack.pop(), "Top of stack should be 20");
            assertEquals(10, stack.pop(), "Next should be 10");
            assertThrows(NoSuchElementException.class, stack::pop, "Popping empty stack should throw");
        });

        runTest("CustomQueue FIFO order and empty dequeue exception", () -> {
            Queue<String> queue = new Queue<>();
            queue.enqueue("First");
            queue.enqueue("Second");
            assertEquals("First", queue.dequeue(), "Front of queue should be First");
            assertEquals("Second", queue.dequeue(), "Next should be Second");
            assertThrows(NoSuchElementException.class, queue::dequeue, "Dequeuing empty queue should throw");
        });

        // Normal: CustomMinHeap ordering
        runTest("CustomMinHeap extracts lowest severity ServiceAlert first", () -> {
            MinHeap<ServiceAlert> heap = new MinHeap<>();
            heap.insert(new ServiceAlert("ALT-01", ServiceAlert.SEVERITY_MINOR, "STP-01", "Minor", 2.0, false));
            heap.insert(new ServiceAlert("ALT-02", ServiceAlert.SEVERITY_CRITICAL, "RTE-01", "Critical", 0.0, true));
            heap.insert(new ServiceAlert("ALT-03", ServiceAlert.SEVERITY_MAJOR, "RTE-02", "Major", 10.0, false));

            assertEquals("ALT-02", heap.extractMin().getAlertId(), "Critical alert should extract first");
            assertEquals("ALT-03", heap.extractMin().getAlertId(), "Major alert should extract second");
            assertEquals("ALT-01", heap.extractMin().getAlertId(), "Minor alert should extract third");
        });

        // Normal & Boundary: CustomBST search, update, delete
        runTest("CustomBST insert, duplicate key rejection, and delete", () -> {
            BinarySearchTree<String, Integer> bst = new BinarySearchTree<>();
            bst.insert("STP-02", 2);
            bst.insert("STP-01", 1);
            bst.insert("STP-03", 3);

            assertEquals(3, bst.size(), "BST size should be 3");
            assertEquals(2, bst.search("STP-02"), "Value for STP-02 should be 2");
            assertThrows(IllegalArgumentException.class, () -> bst.insert("STP-02", 20),
                    "Duplicate key should throw IllegalArgumentException");

            bst.delete("STP-02");
            assertEquals(2, bst.size(), "BST size should be 2 after delete");
            assertTrue(bst.search("STP-02") == null, "Deleted key should return null");
        });
    }

    // --- 2. TransitGraph ---

    private static void testTransitGraph() {
        System.out.println("\n[Suite 2] TransitGraph");

        // Normal: Add stops and routes
        runTest("TransitGraph addStop, addRoute, and lookups", () -> {
            TransitGraph g = new TransitGraph();
            Stop a = new Stop("STP-01", "Alpha", 0, 0);
            Stop b = new Stop("STP-02", "Beta", 3, 4);
            g.addStop(a);
            g.addStop(b);
            g.addRoute(new Route("RTE-01", a, b, 5.0, 10.0, "Line 1"));

            assertEquals(2, g.getVertexCount(), "Vertex count should be 2");
            assertEquals(1, g.getEdgeCount(), "Edge count should be 1");
            assertEquals("Beta", g.getStop("stp-02").getName(), "Case-insensitive lookup should find Beta");
        });

        // Boundary: Removing a vertex cascades to incoming/outgoing edges and re-indexes BST
        runTest("TransitGraph removeStop removes connected edges and re-indexes vertices", () -> {
            TransitGraph g = new TransitGraph();
            Stop a = new Stop("STP-01", "A", 0, 0);
            Stop b = new Stop("STP-02", "B", 1, 1);
            Stop c = new Stop("STP-03", "C", 2, 2);
            g.addStop(a);
            g.addStop(b);
            g.addStop(c);
            g.addRoute(new Route("RTE-01", a, b, 1.0, 3.0, "L1"));
            g.addRoute(new Route("RTE-02", b, c, 1.0, 3.0, "L1"));

            g.removeStop("STP-02");
            assertEquals(2, g.getVertexCount(), "2 stops should remain");
            assertEquals(0, g.getEdgeCount(), "Connected routes should be removed");
            assertEquals(1, g.getStopIndex("STP-03"), "STP-03 index should shift from 2 to 1");
        });

        // Invalid: Duplicate stop & missing stop on route
        runTest("TransitGraph rejects duplicate stops and missing route endpoints", () -> {
            TransitGraph g = new TransitGraph();
            Stop a = new Stop("STP-01", "A", 0, 0);
            Stop ghost = new Stop("STP-99", "Ghost", 5, 5);
            g.addStop(a);

            assertThrows(IllegalArgumentException.class, () -> g.addStop(new Stop("STP-01", "Dup", 1, 1)),
                    "Duplicate stop code should throw");
            assertThrows(NoSuchElementException.class,
                    () -> g.addRoute(new Route("RTE-01", a, ghost, 2.0, 5.0, "L1")),
                    "Route to unadded stop should throw");
        });
    }

    // --- 3. SortingEngine & SearchingEngine ---

    private static void testSortingAndSearching() {
        System.out.println("\n[Suite 3] SortingEngine & SearchingEngine");

        Comparator<TimetableRecord> byTime = Comparator.comparingInt(TimetableRecord::getDepartureMinutes);

        // Normal: All 5 sorting algorithms produce identical sorted output
        runTest("All 5 sorting algorithms produce identical sorted TimetableRecord arrays", () -> {
            TimetableRecord[] base = {
                new TimetableRecord("S1", "R1", "STP-01", "D1", 600, 15),
                new TimetableRecord("S2", "R1", "STP-01", "D2", 480, 10),
                new TimetableRecord("S3", "R1", "STP-01", "D3", 540, 20),
                new TimetableRecord("S4", "R1", "STP-01", "D4", 480, 12),
                new TimetableRecord("S5", "R1", "STP-01", "D5", 720, 25)
            };

            TimetableRecord[] bArr = base.clone();
            TimetableRecord[] sArr = base.clone();
            TimetableRecord[] iArr = base.clone();
            TimetableRecord[] mArr = base.clone();
            TimetableRecord[] qArr = base.clone();

            SortingEngine.bubbleSort(bArr, byTime);
            SortingEngine.selectionSort(sArr, byTime);
            SortingEngine.insertionSort(iArr, byTime);
            SortingEngine.mergeSort(mArr, byTime);
            SortingEngine.quickSort(qArr, byTime);

            for (int i = 0; i < base.length - 1; i++) {
                assertTrue(bArr[i].getDepartureMinutes() <= bArr[i + 1].getDepartureMinutes(), "Bubble not sorted");
                assertEquals(bArr[i].getDepartureMinutes(), sArr[i].getDepartureMinutes(), "Selection mismatch");
                assertEquals(bArr[i].getDepartureMinutes(), iArr[i].getDepartureMinutes(), "Insertion mismatch");
                assertEquals(bArr[i].getDepartureMinutes(), mArr[i].getDepartureMinutes(), "Merge mismatch");
                assertEquals(bArr[i].getDepartureMinutes(), qArr[i].getDepartureMinutes(), "Quick mismatch");
            }
        });

        // Boundary & Normal: Empty array, single element, and search hits/misses
        runTest("SearchingEngine sequential, iterative binary, and recursive binary hits/misses", () -> {
            TimetableRecord[] empty = new TimetableRecord[0];
            TimetableRecord target = new TimetableRecord("T", "R1", "STP-01", "D", 540, 10);
            assertEquals(-1, SearchingEngine.iterativeBinarySearch(empty, target, byTime), "Empty array returns -1");
            TimetableRecord[] sorted = {
                new TimetableRecord("S1", "R1", "STP-01", "D1", 480, 10),
                new TimetableRecord("S2", "R1", "STP-01", "D2", 540, 15),
                new TimetableRecord("S3", "R1", "STP-01", "D3", 600, 20)
            };
            TimetableRecord miss = new TimetableRecord("M", "R1", "STP-01", "D", 999, 10);
            assertEquals(1, SearchingEngine.sequentialSearch(sorted, target, byTime), "Sequential hit at 1");
            assertEquals(1, SearchingEngine.iterativeBinarySearch(sorted, target, byTime), "Iterative binary hit at 1");
            assertEquals(1, SearchingEngine.recursiveBinarySearch(sorted, target, byTime), "Recursive binary hit at 1");
            assertEquals(-1, SearchingEngine.recursiveBinarySearch(sorted, miss, byTime), "Binary miss returns -1");
        });

        // Invalid: Null inputs
        runTest("SortingEngine & SearchingEngine reject null arguments", () -> {
            assertThrows(IllegalArgumentException.class, () -> SortingEngine.mergeSort(null, byTime),
            "Null array should throw");
            assertThrows(IllegalArgumentException.class,
            () -> SearchingEngine.iterativeBinarySearch(new TimetableRecord[0], null, byTime),
            "Null target should throw");
        });
    }

    // --- 4. GraphAlgorithms ---
    private static void testGraphAlgorithms() {
        System.out.println("\n[Suite 4] GraphAlgorithms (BFS, DFS, A* Heuristic)");
        // Normal: BFS minimum hops vs A* heuristic with ServiceAlert detour
        runTest("BFS finds min hops while A* detours around blocked ServiceAlert", () -> {
        TransitGraph g = new TransitGraph();
        Stop a = new Stop("STP-01", "Start", 0, 0);
        Stop b = new Stop("STP-02", "Mid", 2, 2);
        Stop c = new Stop("STP-03", "End", 4, 0);
        g.addStop(a);
        g.addStop(b);
        g.addStop(c);
        // Direct 1-hop route (will be blocked by alert)
        g.addRoute(new Route("RTE-DIRECT", a, c, 4.0, 10.0, "Express"));
        // 2-hop alternate route
        g.addRoute(new Route("RTE-ALT1", a, b, 2.8, 7.0, "Local"));
        g.addRoute(new Route("RTE-ALT2", b, c, 2.8, 7.0, "Local"));
        PathResult bfs = GraphAlgorithms.findMinimumHopPath(g, "STP-01", "STP-03");
        assertEquals(1, bfs.getRoutes().size(), "BFS should choose 1-hop direct route");
        List<ServiceAlert> alerts = new ArrayList<>();
        alerts.add(new ServiceAlert("ALT-01", ServiceAlert.SEVERITY_CRITICAL, "RTE-DIRECT",
        "Road closed", 0.0, true));
        PathResult aStar = GraphAlgorithms.findRecommendedRoute(g, "STP-01", "STP-03", alerts);
        assertEquals(2, aStar.getRoutes().size(), "A* should detour via 2-hop alternate route");
        });
        // Normal & Boundary: DFS reachability, cycle detection, and unreachable destination
        runTest("DFS cycle detection and unreachable stop handling", () -> {
        TransitGraph g = new TransitGraph();
        Stop a = new Stop("STP-01", "A", 0, 0);
        Stop b = new Stop("STP-02", "B", 1, 0);
        Stop island = new Stop("STP-03", "Island", 9, 9);
        g.addStop(a);
        g.addStop(b);
        g.addStop(island);
        g.addRoute(new Route("RTE-01", a, b, 1.0, 2.0, "Loop"));
        assertTrue(!GraphAlgorithms.hasCycle(g), "Acyclic graph should return false");
        g.addRoute(new Route("RTE-02", b, a, 1.0, 2.0, "Loop"));
        assertTrue(GraphAlgorithms.hasCycle(g), "Graph with A->B->A cycle should return true");
        PathResult unreachable = GraphAlgorithms.findRecommendedRoute(g, "STP-01", "STP-03", null);
        assertTrue(!unreachable.isFound(), "Path to disconnected island should not be found");
        });
    }
    // --- 5. SimulatorController Integration ---
    private static void testSimulatorController() {
        System.out.println("\n[Suite 5] SimulatorController Integration");
        runTest("Passenger boarding dequeues FIFO and records TripRecord in LinkedList", () -> {
            SimulatorController ctrl = new SimulatorController();
            // Pre-seeded PAX-101 (Maria Santos) is waiting at STP-01 heading to STP-06
            List<Passenger> boarded = ctrl.simulateVehicleDeparture("RTE-06", 5);
            assertTrue(!boarded.isEmpty(), "At least one passenger should board RTE-06");
            Passenger p101 = ctrl.getPassenger("PAX-101");
            assertEquals(1, p101.getTripHistory().size(), "PAX-101 should have 1 completed leg");
            assertEquals("STP-05", p101.getCurrentStop().getStopCode(), "PAX-101 should now be at STP-05");
        });
        runTest("Undo Stack reverts added stop in SimulatorController", () -> {
            SimulatorController ctrl = new SimulatorController();
            int initialStops = ctrl.getGraph().getVertexCount();
            ctrl.addStop("STP-99", "Temp Hub", 5.0, 5.0);
            assertEquals(initialStops + 1, ctrl.getGraph().getVertexCount(), "Stop count should increase by 1");
            ctrl.undoLastNetworkChange();
            assertEquals(initialStops, ctrl.getGraph().getVertexCount(), "Undo should restore original stop count");
        });
    }
    // --- Assertion & Test Runner Helpers ---
    private static void runTest(String testName, Runnable testBody) {
        try {
            testBody.run();
            passedCount++;
            System.out.println("  [PASS] " + testName);
        } catch (Throwable t) {
            failedCount++;
            System.out.println("  [FAIL] " + testName + " -> " + t.getMessage());
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
    }
    }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) return;
        if (expected != null && expected.equals(actual)) return;
        throw new AssertionError(message + " (Expected: " + expected + ", Actual: " + actual + ")");
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
            return;
        }
        throw new AssertionError(message + " (Expected " + expectedType.getSimpleName()
        + ", but got " + t.getClass().getSimpleName() + ")");
        }
        throw new AssertionError(message + " (No exception was thrown)");
    }
}