package ui;

import algorithms.GraphAlgorithms;
import algorithms.GraphAlgorithms.PathResult;
import algorithms.SearchingEngine;
import algorithms.SortingEngine;
import model.Passenger;
import model.Route;
import model.RouteChangeAction;
import model.RouteChangeAction.ActionType;
import model.ServiceAlert;
import model.Stop;
import model.TimetableRecord;
import structures.BinarySearchTree;
import structures.MinHeap;
import structures.Stack;
import structures.LinkedList;
import structures.TransitGraph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Coordinates all data structures and algorithms for the Route & Passenger Simulator.
 */
public class SimulatorController {

    private final TransitGraph graph;
    private final Stack<RouteChangeAction> undoStack;
    private final MinHeap<ServiceAlert> alertHeap;
    private final BinarySearchTree<String, Passenger> passengerIndex;
    private final List<TimetableRecord> timetableList;

    private int simulatedMinutes = 480; // Starts at 08:00 AM
    private int passengerCounter = 100;
    private int alertCounter = 1;

    public SimulatorController() {
        this.graph = new TransitGraph();
        this.undoStack = new Stack<>();
        this.alertHeap = new MinHeap<>();
        this.passengerIndex = new BinarySearchTree<>();
        this.timetableList = new ArrayList<>();
        seedSampleData();
    }

    // --- Pre-loaded Realistic Transit Data ---

    private void seedSampleData() {
        // 1. Stops (with x, y coordinates in km for Euclidean heuristic)
        Stop s1 = new Stop("STP-01", "IT Park Terminal", 2.0, 6.0);
        Stop s2 = new Stop("STP-02", "Ayala Center Cebu", 1.5, 4.0);
        Stop s3 = new Stop("STP-03", "Fuente Osmena Circle", 0.5, 2.5);
        Stop s4 = new Stop("STP-04", "Colon Downtown Hub", 1.0, 1.0);
        Stop s5 = new Stop("STP-05", "SM City Cebu", 3.5, 3.0);
        Stop s6 = new Stop("STP-06", "Mactan Airport Terminal", 8.5, 4.5);

        graph.addStop(s1);
        graph.addStop(s2);
        graph.addStop(s3);
        graph.addStop(s4);
        graph.addStop(s5);
        graph.addStop(s6);

        // 2. Routes (directed connections across multiple transit lines)
        graph.addRoute(new Route("RTE-01", s1, s2, 2.5, 8.0, "MyBus Red Line"));
        graph.addRoute(new Route("RTE-02", s2, s3, 2.0, 7.0, "MyBus Red Line"));
        graph.addRoute(new Route("RTE-03", s3, s4, 1.8, 6.0, "MyBus Red Line"));
        graph.addRoute(new Route("RTE-04", s2, s5, 2.8, 9.0, "CIBUS Blue Line"));
        graph.addRoute(new Route("RTE-05", s5, s6, 6.5, 18.0, "Airport Express"));
        graph.addRoute(new Route("RTE-06", s1, s5, 3.8, 12.0, "CIBUS Blue Line"));
        graph.addRoute(new Route("RTE-07", s4, s5, 3.5, 11.0, "Harbor Shuttle"));
        graph.addRoute(new Route("RTE-08", s6, s5, 6.5, 18.0, "Airport Express"));
        graph.addRoute(new Route("RTE-09", s5, s2, 2.8, 9.0, "CIBUS Blue Line"));
        graph.addRoute(new Route("RTE-10", s2, s1, 2.5, 8.0, "MyBus Red Line"));

        // 3. Initial Service Alerts (stored in CustomMinHeap)
        issueAlert(ServiceAlert.SEVERITY_MAJOR, "RTE-04", "Heavy rush-hour congestion near Mabolo", 12.0, false);
        issueAlert(ServiceAlert.SEVERITY_MINOR, "STP-03", "Minor roadwork lane merge", 3.0, false);

        // 4. Initial Passengers (indexed in CustomBST & queued at Stops)
        spawnPassenger("Maria Santos", "STP-01", "STP-06");
        spawnPassenger("Juan Dela Cruz", "STP-01", "STP-04");
        spawnPassenger("Kenji Takahashi", "STP-02", "STP-06");

        // 5. Initial Timetable Records
        timetableList.add(new TimetableRecord("SCH-01", "RTE-01", "STP-01", "Ayala Center Cebu", 480, 8));
        timetableList.add(new TimetableRecord("SCH-02", "RTE-06", "STP-01", "SM City Cebu", 490, 12));
        timetableList.add(new TimetableRecord("SCH-03", "RTE-05", "STP-05", "Mactan Airport", 510, 18));
        timetableList.add(new TimetableRecord("SCH-04", "RTE-02", "STP-02", "Fuente Osmena", 495, 7));
        timetableList.add(new TimetableRecord("SCH-05", "RTE-07", "STP-04", "SM City Cebu", 505, 11));
        timetableList.add(new TimetableRecord("SCH-06", "RTE-08", "STP-06", "SM City Cebu", 540, 18));
    }

    // --- 1. Network Management & Undo Stack ---

    public void addStop(String code, String name, double x, double y) {
        Stop stop = new Stop(code, name, x, y);
        graph.addStop(stop);
        undoStack.push(RouteChangeAction.forStopChange(ActionType.ADD_STOP, stop));
    }

    public void removeStop(String stopCode) {
        Stop removed = graph.removeStop(stopCode);
        undoStack.push(RouteChangeAction.forStopChange(ActionType.REMOVE_STOP, removed));
    }

    public void addRoute(String routeCode, String srcCode, String dstCode,
                         double distKm, double timeMin, String lineName) {
        Stop src = graph.getStop(srcCode);
        Stop dst = graph.getStop(dstCode);
        if (src == null || dst == null) {
            throw new NoSuchElementException("Both source and destination stops must exist.");
        }
        Route route = new Route(routeCode, src, dst, distKm, timeMin, lineName);
        graph.addRoute(route);
        undoStack.push(RouteChangeAction.forRouteChange(ActionType.ADD_ROUTE, route));
    }

    public void removeRoute(String routeCode) {
        Route removed = graph.removeRoute(routeCode);
        undoStack.push(RouteChangeAction.forRouteChange(ActionType.REMOVE_ROUTE, removed));
    }

    public void toggleRouteOperational(String routeCode) {
        Route route = graph.getRoute(routeCode);
        if (route == null) {
            throw new NoSuchElementException("Route not found: " + routeCode);
        }
        boolean previous = route.isOperational();
        route.setOperational(!previous);
        undoStack.push(RouteChangeAction.forStatusToggle(route, previous));
    }

    public String undoLastNetworkChange() {
        if (undoStack.isEmpty()) {
            return "Nothing to undo—history stack is empty.";
        }
        RouteChangeAction action = undoStack.pop();
        switch (action.getActionType()) {
            case ADD_STOP:
                graph.removeStop(action.getAffectedStop().getStopCode());
                break;
            case REMOVE_STOP:
                graph.addStop(action.getAffectedStop());
                break;
            case ADD_ROUTE:
                graph.removeRoute(action.getAffectedRoute().getRouteCode());
                break;
            case REMOVE_ROUTE:
                graph.addRoute(action.getAffectedRoute());
                break;
            case UPDATE_ROUTE_WEIGHTS:
                Route rWeight = action.getAffectedRoute();
                rWeight.setDistanceKm(action.getPreviousDistanceKm());
                rWeight.setTravelTimeMinutes(action.getPreviousTravelTimeMinutes());
                break;
            case TOGGLE_ROUTE_STATUS:
                action.getAffectedRoute().setOperational(action.isPreviousOperationalState());
                break;
        }
        return "Reverted action: " + action;
    }

    // --- 2. Passenger & Boarding Simulation ---

    public Passenger spawnPassenger(String name, String originCode, String destCode) {
        Stop origin = graph.getStop(originCode);
        Stop dest = graph.getStop(destCode);
        if (origin == null || dest == null) {
            throw new NoSuchElementException("Invalid origin or destination stop code.");
        }
        String id = "PAX-" + (++passengerCounter);
        Passenger p = new Passenger(id, name, origin, dest);
        passengerIndex.insert(id, p);
        if (!p.hasReachedDestination()) {
            origin.enqueuePassenger(p);
        }
        return p;
    }

    /**
     * Simulates a vehicle departing along a Route, boarding up to `capacity`
     * waiting passengers from the source stop's FIFO queue.
     */
    public List<Passenger> simulateVehicleDeparture(String routeCode, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Vehicle capacity must be at least 1.");
        }
        Route route = graph.getRoute(routeCode);
        if (route == null) {
            throw new NoSuchElementException("Route not found: " + routeCode);
        }
        if (!route.isOperational()) {
            throw new IllegalStateException("Cannot dispatch vehicle: Route " + routeCode + " is suspended.");
        }

        Stop origin = route.getSource();
        Stop destination = route.getDestination();
        List<Passenger> boarded = new ArrayList<>();

        String timestamp = formatClock(simulatedMinutes);
        simulatedMinutes = (simulatedMinutes + (int) Math.ceil(route.getTravelTimeMinutes())) % 1440;

        while (boarded.size() < capacity && origin.hasWaitingPassengers()) {
            Passenger p = origin.dequeuePassenger();
            p.completeLeg(route, timestamp);
            boarded.add(p);

            // Re-enqueue at destination if passenger still has further legs to travel
            if (!p.hasReachedDestination()) {
                destination.enqueuePassenger(p);
            }
        }
        return boarded;
    }

    public Passenger getPassenger(String passengerId) {
        if (passengerId == null || passengerId.trim().isEmpty()) {
            return null;
        }
        return passengerIndex.search(passengerId.trim().toUpperCase());
    }

    public LinkedList<Passenger> getAllPassengersSorted() {
        return passengerIndex.inOrderValues();
    }

    // --- 3. Alert Center (CustomMinHeap) ---

    public ServiceAlert issueAlert(int severity, String targetCode, String description,
                                   double penaltyMinutes, boolean blocksTraffic) {
        String id = String.format("ALT-%02d", alertCounter++);
        ServiceAlert alert = new ServiceAlert(id, severity, targetCode, description, penaltyMinutes, blocksTraffic);
        alertHeap.insert(alert);
        return alert;
    }

    public ServiceAlert peekTopAlert() {
        return alertHeap.isEmpty() ? null : alertHeap.peekMin();
    }

    public ServiceAlert resolveTopAlert() {
        return alertHeap.isEmpty() ? null : alertHeap.extractMin();
    }

    public List<ServiceAlert> getActiveAlertsSnapshot() {
        List<ServiceAlert> snapshot = new ArrayList<>();
        MinHeap<ServiceAlert> temp = new MinHeap<>();

        while (!alertHeap.isEmpty()) {
            ServiceAlert alert = alertHeap.extractMin();
            snapshot.add(alert);
            temp.insert(alert);
        }
        while (!temp.isEmpty()) {
            alertHeap.insert(temp.extractMin());
        }
        return snapshot;
    }

    // --- 4. Route Planner (GraphAlgorithms) ---

    public PathResult planMinimumHopRoute(String startCode, String endCode) {
        return GraphAlgorithms.findMinimumHopPath(graph, startCode, endCode);
    }

    public PathResult planRecommendedRoute(String startCode, String endCode) {
        return GraphAlgorithms.findRecommendedRoute(graph, startCode, endCode, getActiveAlertsSnapshot());
    }

    public LinkedList<Stop> runDfsReachability(String startCode) {
        return GraphAlgorithms.dfsTraversal(graph, startCode);
    }

    public boolean checkNetworkCycles() {
        return GraphAlgorithms.hasCycle(graph);
    }

    // --- 5. Timetable Explorer (SortingEngine & SearchingEngine) ---

    public TimetableRecord[] getRawTimetable() {
        return timetableList.toArray(new TimetableRecord[0]);
    }

    public TimetableRecord[] getSortedTimetable(int sortChoice, int comparatorChoice) {
        TimetableRecord[] arr = timetableList.toArray(new TimetableRecord[0]);
        Comparator<TimetableRecord> comp = getTimetableComparator(comparatorChoice);

        switch (sortChoice) {
            case 1: SortingEngine.bubbleSort(arr, comp); break;
            case 2: SortingEngine.selectionSort(arr, comp); break;
            case 3: SortingEngine.insertionSort(arr, comp); break;
            case 4: SortingEngine.mergeSort(arr, comp); break;
            case 5: SortingEngine.quickSort(arr, comp); break;
            default: throw new IllegalArgumentException("Invalid sorting algorithm choice.");
        }
        return arr;
    }

    public int searchTimetableByTime(int searchChoice, String hhmm) {
        int targetMins = TimetableRecord.parseTimeToMinutes(hhmm);
        Comparator<TimetableRecord> byTime = Comparator.comparingInt(TimetableRecord::getDepartureMinutes);

        TimetableRecord[] arr = timetableList.toArray(new TimetableRecord[0]);
        TimetableRecord probe = new TimetableRecord("PROBE", "RTE-00", "STP-00", "Probe", targetMins, 1);

        if (searchChoice == 1) {
            return SearchingEngine.sequentialSearch(arr, probe, byTime);
        }

        // Binary search requires pre-sorted array
        SortingEngine.mergeSort(arr, byTime);
        if (searchChoice == 2) {
            return SearchingEngine.iterativeBinarySearch(arr, probe, byTime);
        } else if (searchChoice == 3) {
            return SearchingEngine.recursiveBinarySearch(arr, probe, byTime);
        }
        throw new IllegalArgumentException("Invalid search algorithm choice.");
    }

    public TimetableRecord[] getSortedTimetableByTime() {
        TimetableRecord[] arr = timetableList.toArray(new TimetableRecord[0]);
        SortingEngine.mergeSort(arr, Comparator.comparingInt(TimetableRecord::getDepartureMinutes));
        return arr;
    }

    private Comparator<TimetableRecord> getTimetableComparator(int choice) {
        switch (choice) {
            case 1: return Comparator.comparingInt(TimetableRecord::getDepartureMinutes);
            case 2: return Comparator.comparingInt(TimetableRecord::getDurationMinutes);
            case 3: return Comparator.comparing(TimetableRecord::getRouteCode);
            default: throw new IllegalArgumentException("Invalid sort criteria choice.");
        }
    }

    public TransitGraph getGraph() {
        return graph;
    }

    public String getFormattedClock() {
        return formatClock(simulatedMinutes);
    }

    private String formatClock(int totalMinutes) {
        return String.format("%02d:%02d", (totalMinutes / 60) % 24, totalMinutes % 60);
    }
}