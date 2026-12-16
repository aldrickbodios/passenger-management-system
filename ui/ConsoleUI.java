package ui;

import algorithms.GraphAlgorithms.PathResult;
import benchmark.BenchmarkHarness;
import model.Passenger;
import model.ServiceAlert;
import model.Stop;
import model.TimetableRecord;
import model.TripRecord;
import structures.LinkedList;

import java.util.List;
import java.util.Scanner;

/**
 * Menu-driven console interface for the Route and Passenger Simulator.
 */
public class ConsoleUI {

    private final SimulatorController controller;
    private final Scanner scanner;

    public ConsoleUI() {
        this.controller = new SimulatorController();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        new ConsoleUI().start();
    }

    public void start() {
        System.out.println("==================================================================");
        System.out.println("            WELCOME TO THE ROUTE & PASSENGER SIMULATOR            ");
        System.out.println("==================================================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Select an option: ");

            try {
                switch (choice) {
                    case 1: handleNetworkMenu(); break;
                    case 2: handlePassengerMenu(); break;
                    case 3: handleAlertMenu(); break;
                    case 4: handleRoutePlannerMenu(); break;
                    case 5: handleTimetableMenu(); break;
                    case 6: BenchmarkHarness.runAllBenchmarks(); break;
                    case 0:
                        running = false;
                        System.out.println("Exiting simulator. Goodbye!");
                        break;
                    default:
                        System.out.println("[!] Invalid option. Please choose 0-6.");
                }
            } catch (Exception e) {
                System.out.println("[Error] " + e.getMessage());
            }
        }
        scanner.close();
    }

    private void printMainMenu() {
        ServiceAlert topAlert = controller.peekTopAlert();
        String alertBanner = (topAlert == null)
                ? "None"
                : topAlert.getAlertId() + " (" + topAlert.getSeverityLabel() + ")";

        System.out.println("\n------------------------------------------------------------------");
        System.out.printf(" Sim Clock: %s | Stops: %d | Routes: %d | Top Alert: %s%n",
                controller.getFormattedClock(),
                controller.getGraph().getVertexCount(),
                controller.getGraph().getEdgeCount(),
                alertBanner);
        System.out.println("------------------------------------------------------------------");
        System.out.println("1. Network Management (Stops, Routes, Graph View, Undo Stack)");
        System.out.println("2. Passenger & Boarding Simulation (Queues & LinkedList History)");
        System.out.println("3. Service Alert Center (Min-Heap Priority Queue)");
        System.out.println("4. Route Planner (BFS Minimum-Hop vs. A* Heuristic + DFS)");
        System.out.println("5. Timetable Explorer (5 Sorts & 3 Search Algorithms)");
        System.out.println("6. Run Performance Benchmark Harness");
        System.out.println("0. Exit");
    }

    // --- Module 1: Network Management ---

    private void handleNetworkMenu() {
        System.out.println("\n--- Network Management ---");
        System.out.println("1. View Transit Graph & All Stops");
        System.out.println("2. Add Stop");
        System.out.println("3. Remove Stop");
        System.out.println("4. Add Route");
        System.out.println("5. Remove Route");
        System.out.println("6. Suspend / Re-open Route");
        System.out.println("7. Undo Last Network Change (Stack Pop)");
        int sub = readInt("Choice: ");

        switch (sub) {
            case 1:
                System.out.println("\n" + controller.getGraph());
                System.out.println("Stops (Sorted by Code via BST):");
                for (Stop s : controller.getGraph().getSortedStopsByCode()) {
                    System.out.println("  - " + s);
                }
                break;
            case 2:
                String code = readString("Stop Code (e.g., STP-07): ");
                String name = readString("Stop Name: ");
                double x = readDouble("X Coordinate (km): ");
                double y = readDouble("Y Coordinate (km): ");
                controller.addStop(code, name, x, y);
                System.out.println("[OK] Stop added.");
                break;
            case 3:
                String remStop = readString("Stop Code to remove: ");
                controller.removeStop(remStop);
                System.out.println("[OK] Stop removed.");
                break;
            case 4:
                String rCode = readString("Route Code (e.g., RTE-11): ");
                String src = readString("Source Stop Code: ");
                String dst = readString("Destination Stop Code: ");
                double dist = readDouble("Distance (km): ");
                double time = readDouble("Travel Time (minutes): ");
                String line = readString("Line Name: ");
                controller.addRoute(rCode, src, dst, dist, time, line);
                System.out.println("[OK] Route added.");
                break;
            case 5:
                String remRoute = readString("Route Code to remove: ");
                controller.removeRoute(remRoute);
                System.out.println("[OK] Route removed.");
                break;
            case 6:
                String togRoute = readString("Route Code to toggle status: ");
                controller.toggleRouteOperational(togRoute);
                System.out.println("[OK] Route status toggled.");
                break;
            case 7:
                System.out.println("[Undo] " + controller.undoLastNetworkChange());
                break;
            default:
                System.out.println("[!] Invalid choice.");
        }
    }

    // --- Module 2: Passenger & Boarding Simulation ---

    private void handlePassengerMenu() {
        System.out.println("\n--- Passenger & Boarding Simulation ---");
        System.out.println("1. List All Passengers & Stop Queues");
        System.out.println("2. Spawn New Passenger (Enqueue at Origin)");
        System.out.println("3. Simulate Vehicle Departure (Dequeue & Log Trip)");
        System.out.println("4. Inspect Passenger Trip History (LinkedList)");
        int sub = readInt("Choice: ");

        switch (sub) {
            case 1:
                System.out.println("\nRegistered Passengers:");
                for (Passenger p : controller.getAllPassengersSorted()) {
                    System.out.println("  - " + p);
                }
                System.out.println("\nStop Boarding Queues:");
                for (Stop s : controller.getGraph().getAllStops()) {
                    System.out.println("  - " + s);
                }
                break;
            case 2:
                String name = readString("Passenger Name: ");
                String orig = readString("Origin Stop Code: ");
                String dest = readString("Destination Stop Code: ");
                Passenger created = controller.spawnPassenger(name, orig, dest);
                System.out.println("[OK] Spawned: " + created);
                break;
            case 3:
                String routeCode = readString("Route Code departing: ");
                int cap = readInt("Vehicle Seat Capacity: ");
                List<Passenger> boarded = controller.simulateVehicleDeparture(routeCode, cap);
                System.out.printf("[OK] %d passenger(s) boarded %s:%n", boarded.size(), routeCode.toUpperCase());
                for (Passenger p : boarded) {
                    System.out.println("  -> " + p);
                }
                break;
            case 4:
                String paxId = readString("Passenger ID (e.g., PAX-101): ");
                Passenger p = controller.getPassenger(paxId);
                if (p == null) {
                    System.out.println("[!] Passenger not found.");
                } else {
                    System.out.println("\n" + p);
                    LinkedList<TripRecord> history = p.getTripHistory();
                    if (history.isEmpty()) {
                        System.out.println("  No completed trips yet.");
                    } else {
                        for (TripRecord tr : history) {
                            System.out.println("  * " + tr);
                        }
                        System.out.printf("  Total: %.1f km | %.0f min%n",
                                p.getTotalDistanceTraveled(), p.getTotalTravelMinutes());
                    }
                }
                break;
            default:
                System.out.println("[!] Invalid choice.");
        }
    }

    // --- Module 3: Service Alert Center ---

    private void handleAlertMenu() {
        System.out.println("\n--- Service Alert Center (Min-Heap Priority Queue) ---");
        System.out.println("1. View All Active Alerts (Priority Order)");
        System.out.println("2. Issue New Service Alert");
        System.out.println("3. Resolve Highest-Priority Alert (Extract-Min)");
        int sub = readInt("Choice: ");

        switch (sub) {
            case 1:
                List<ServiceAlert> alerts = controller.getActiveAlertsSnapshot();
                if (alerts.isEmpty()) {
                    System.out.println("No active service alerts.");
                } else {
                    for (ServiceAlert a : alerts) {
                        System.out.println("  " + a);
                    }
                }
                break;
            case 2:
                int sev = readInt("Severity (1 = Critical, 2 = Major, 3 = Minor): ");
                String target = readString("Target Stop or Route Code (e.g., RTE-04 or STP-02): ");
                String desc = readString("Description: ");
                double penalty = readDouble("Delay Penalty in minutes (0 if blocked): ");
                String blockStr = readString("Blocks traffic completely? (y/n): ");
                boolean blocks = blockStr.equalsIgnoreCase("y");
                ServiceAlert created = controller.issueAlert(sev, target, desc, penalty, blocks);
                System.out.println("[OK] Issued: " + created);
                break;
            case 3:
                ServiceAlert resolved = controller.resolveTopAlert();
                if (resolved == null) {
                    System.out.println("No alerts to resolve.");
                } else {
                    System.out.println("[OK] Resolved top alert: " + resolved);
                }
                break;
            default:
                System.out.println("[!] Invalid choice.");
        }
    }
    // --- Module 4: Route Planner ---
    private void handleRoutePlannerMenu() {
        System.out.println("\n--- Route Planner & Graph Traversal ---");
        System.out.println("1. Compare Minimum-Hop Path (BFS) vs. Recommended Path (A* Heuristic)");
        System.out.println("2. Check Reachable Stops from Origin (DFS)");
        System.out.println("3. Detect Circular Routes / Cycles in Network (DFS)");
        int sub = readInt("Choice: ");

        switch (sub) {
            case 1:
                String start = readString("Origin Stop Code: ");
                String end = readString("Destination Stop Code: ");

                PathResult bfsResult = controller.planMinimumHopRoute(start, end);
                PathResult aStarResult = controller.planRecommendedRoute(start, end);

                System.out.println("\n[A] Minimum-Hop Path (BFS):");
                System.out.print(bfsResult);

                System.out.println("\n[B] Heuristic Recommended Path (A* with Alerts & Transfer Penalties):");
                System.out.print(aStarResult);
                break;
            case 2:
                String origin = readString("Starting Stop Code: ");
                LinkedList<Stop> reachable = controller.runDfsReachability(origin);
                System.out.println("Reachable stops via DFS (" + reachable.size() + "):");
                for (Stop s : reachable) {
                    System.out.println("  -> " + s.getStopCode() + " (" + s.getName() + ")");
                }
                break;
            case 3:
                boolean hasCycle = controller.checkNetworkCycles();
                System.out.println("Network contains directed cycle(s): " + (hasCycle ? "YES" : "NO"));
                break;
            default:
                System.out.println("[!] Invalid choice.");
        }
    }

    // --- Module 5: Timetable Explorer ---

    private void handleTimetableMenu() {
        System.out.println("\n--- Timetable Explorer ---");
        System.out.println("1. Sort & Display Timetable");
        System.out.println("2. Search Departure Time (HH:MM)");
        int sub = readInt("Choice: ");

        if (sub == 1) {
            System.out.println("Sort By: 1=Departure Time | 2=Duration | 3=Route Code");
            int criteria = readInt("Criteria: ");
            System.out.println("Algorithm: 1=Bubble | 2=Selection | 3=Insertion | 4=Merge | 5=Quick");
            int algo = readInt("Algorithm: ");

            long t0 = System.nanoTime();
            TimetableRecord[] sorted = controller.getSortedTimetable(algo, criteria);
            long elapsed = System.nanoTime() - t0;

            System.out.printf("\nSorted Timetable (completed in %.4f ms):%n", elapsed / 1_000_000.0);
            for (TimetableRecord tr : sorted) {
                System.out.println("  " + tr);
            }
        } else if (sub == 2) {
            String timeStr = readString("Target Departure Time (HH:MM, e.g., 08:15): ");
            System.out.println("Search Method: 1=Sequential | 2=Iterative Binary | 3=Recursive Binary");
            int method = readInt("Method: ");

            int idx = controller.searchTimetableByTime(method, timeStr);
            if (idx == -1) {
                System.out.println("No scheduled departure found at " + timeStr + ".");
            } else {
                TimetableRecord[] ref = (method == 1)
                        ? controller.getRawTimetable()
                        : controller.getSortedTimetableByTime();
                System.out.println("[Found at index " + idx + "] " + ref[idx]);
            }
        } else {
            System.out.println("[!] Invalid choice.");
        }
    }
    // --- Safe Input Helpers ---
    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid number.");
            }
        }
    }
}

//testing if this part can be edited directly...
