package algorithms;

import model.Route;
import model.ServiceAlert;
import model.Stop;
import structures.LinkedList;
import structures.MinHeap;
import structures.Queue;
import structures.Stack;
import structures.TransitGraph;

import java.util.Arrays;
import java.util.List;

/**
 * Graph traversal and pathfinding algorithms for TransitGraph:
 * 1. BFS (minimum-hop path)
 * 2. DFS (reachability & cycle detection)
 * 3. A* Heuristic Pathfinding (factoring in transfer penalties and active ServiceAlerts)
 */
public class GraphAlgorithms {

    public static final double TRANSFER_PENALTY_MINUTES = 5.0;
    public static final double AVERAGE_SPEED_KM_PER_MIN = 0.5; // ~30 km/h city transit heuristic

    /**
     * Encapsulates a computed itinerary result (ordered sequence of Routes + summary metrics).
     */
    public static class PathResult {
        private final LinkedList<Route> routes;
        private final double totalDistanceKm;
        private final double totalEstimatedMinutes;
        private final int transferCount;

        public PathResult(LinkedList<Route> routes, double totalDistanceKm,
                          double totalEstimatedMinutes, int transferCount) {
            this.routes = routes;
            this.totalDistanceKm = totalDistanceKm;
            this.totalEstimatedMinutes = totalEstimatedMinutes;
            this.transferCount = transferCount;
        }

        public LinkedList<Route> getRoutes() {
            return routes;
        }

        public double getTotalDistanceKm() {
            return totalDistanceKm;
        }

        public double getTotalEstimatedMinutes() {
            return totalEstimatedMinutes;
        }

        public int getTransferCount() {
            return transferCount;
        }

        public boolean isFound() {
            return routes != null && !routes.isEmpty();
        }

        @Override
        public String toString() {
            if (!isFound()) {
                return "No viable path found.";
            }
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Stops: %d | Transfers: %d | Distance: %.1f km | Est. Time: %.1f min\n",
                    routes.size() + 1, transferCount, totalDistanceKm, totalEstimatedMinutes));
            int leg = 1;
            for (Route r : routes) {
                sb.append(String.format("  Leg %d: %s\n", leg++, r));
            }
            return sb.toString();
        }
    }

    private static class AStarNode implements Comparable<AStarNode> {
        final int vertexIndex;
        final double gCost; // Actual cost from start
        final double fCost; // gCost + heuristic
        final String currentLine;

        AStarNode(int vertexIndex, double gCost, double fCost, String currentLine) {
            this.vertexIndex = vertexIndex;
            this.gCost = gCost;
            this.fCost = fCost;
            this.currentLine = currentLine;
        }

        @Override
        public int compareTo(AStarNode other) {
            return Double.compare(this.fCost, other.fCost);
        }
    }

    private GraphAlgorithms() {
        // Utility class
    }

    // --- 1. Breadth-First Search (Minimum-Hop Path) ---

    /**
     * Finds the route with the fewest intermediate stops using BFS and CustomQueue.
     * Time: O(V + E) | Space: O(V)
     */
    public static PathResult findMinimumHopPath(TransitGraph graph, String startCode, String endCode) {
        validateGraphAndStops(graph, startCode, endCode);

        int startIdx = graph.getStopIndexOrThrow(startCode);
        int endIdx = graph.getStopIndexOrThrow(endCode);
        int n = graph.getVertexCount();

        if (startIdx == endIdx) {
            return new PathResult(new LinkedList<>(), 0.0, 0.0, 0);
        }

        boolean[] visited = new boolean[n];
        Route[] parentRoute = new Route[n];
        Queue<Integer> queue = new Queue<>();

        visited[startIdx] = true;
        queue.enqueue(startIdx);

        while (!queue.isEmpty()) {
            int currentIdx = queue.dequeue();
            if (currentIdx == endIdx) {
                return reconstructPath(graph, startIdx, endIdx, parentRoute, null);
            }

            for (Route edge : graph.getOutgoingRoutes(currentIdx)) {
                if (!edge.isOperational()) {
                    continue;
                }
                int neighborIdx = graph.getStopIndexOrThrow(edge.getDestination().getStopCode());
                if (!visited[neighborIdx]) {
                    visited[neighborIdx] = true;
                    parentRoute[neighborIdx] = edge;
                    queue.enqueue(neighborIdx);
                }
            }
        }

        return new PathResult(new LinkedList<>(), 0.0, 0.0, 0);
    }

    // --- 2. Depth-First Search (Reachability & Cycle Detection) ---

    /**
     * Performs iterative DFS starting from startCode using CustomStack.
     * Time: O(V + E) | Space: O(V)
     */
    public static LinkedList<Stop> dfsTraversal(TransitGraph graph, String startCode) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }
        int startIdx = graph.getStopIndexOrThrow(startCode);
        int n = graph.getVertexCount();

        boolean[] visited = new boolean[n];
        Stack<Integer> stack = new Stack<>();
        LinkedList<Stop> visitedOrder = new LinkedList<>();

        stack.push(startIdx);

        while (!stack.isEmpty()) {
            int currentIdx = stack.pop();
            if (visited[currentIdx]) {
                continue;
            }
            visited[currentIdx] = true;
            visitedOrder.addLast(graph.getStopByIndex(currentIdx));

            List<Route> neighbors = graph.getOutgoingRoutes(currentIdx);
            for (int i = neighbors.size() - 1; i >= 0; i--) {
                Route edge = neighbors.get(i);
                if (!edge.isOperational()) continue;
                int neighborIdx = graph.getStopIndexOrThrow(edge.getDestination().getStopCode());
                if (!visited[neighborIdx]) {
                    stack.push(neighborIdx);
                }
            }
        }
        return visitedOrder;
    }

    /**
     * Checks whether the operational transit graph contains any directed cycle using DFS.
     * Time: O(V + E) | Space: O(V)
     */
    public static boolean hasCycle(TransitGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }
        int n = graph.getVertexCount();
        int[] state = new int[n]; // 0 = unvisited, 1 = visiting (on stack), 2 = visited

        for (int i = 0; i < n; i++) {
            if (state[i] == 0 && dfsCycleCheck(graph, i, state)) {
                return true;
            }
        }
        return false;
    }

    private static boolean dfsCycleCheck(TransitGraph graph, int currentIdx, int[] state) {
        state[currentIdx] = 1;
        for (Route edge : graph.getOutgoingRoutes(currentIdx)) {
            if (!edge.isOperational()) continue;
            int nextIdx = graph.getStopIndexOrThrow(edge.getDestination().getStopCode());
            if (state[nextIdx] == 1) {
                return true;
            }
            if (state[nextIdx] == 0 && dfsCycleCheck(graph, nextIdx, state)) {
                return true;
            }
        }
        state[currentIdx] = 2;
        return false;
    }

    // --- 3. Heuristic Route Recommendation (A* Search with Alerts & Transfer Penalties) ---

    /**
     * Finds the optimal route using A* search, factoring in:
     * - Base travel time
     * - Line transfer penalties (+5 min when switching lines)
     * - Active ServiceAlerts (blocks traffic or adds delay penalties)
     * - Straight-line Euclidean heuristic to destination
     *
     * Time: O((V + E) log V) | Space: O(V)
     */
    public static PathResult findRecommendedRoute(TransitGraph graph, String startCode,
                                                  String endCode, List<ServiceAlert> activeAlerts) {
        validateGraphAndStops(graph, startCode, endCode);

        int startIdx = graph.getStopIndexOrThrow(startCode);
        int endIdx = graph.getStopIndexOrThrow(endCode);
        Stop goalStop = graph.getStopByIndex(endIdx);
        int n = graph.getVertexCount();

        if (startIdx == endIdx) {
            return new PathResult(new LinkedList<>(), 0.0, 0.0, 0);
        }

        double[] bestG = new double[n];
        Arrays.fill(bestG, Double.POSITIVE_INFINITY);
        Route[] parentRoute = new Route[n];

        MinHeap<AStarNode> openSet = new MinHeap<>();
        bestG[startIdx] = 0.0;
        double initialHeuristic = estimateRemainingMinutes(graph.getStopByIndex(startIdx), goalStop);
        openSet.insert(new AStarNode(startIdx, 0.0, initialHeuristic, null));

        while (!openSet.isEmpty()) {
            AStarNode current = openSet.extractMin();
            int u = current.vertexIndex;

            if (u == endIdx) {
                return reconstructPath(graph, startIdx, endIdx, parentRoute, activeAlerts);
            }

            if (current.gCost > bestG[u]) {
                continue; // Skip stale entry
            }

            for (Route edge : graph.getOutgoingRoutes(u)) {
                if (!edge.isOperational()) {
                    continue;
                }

                // Check active ServiceAlerts for blockages or delay penalties
                double alertPenalty = computeAlertPenalty(edge, activeAlerts);
                if (Double.isInfinite(alertPenalty)) {
                    continue; // Blocked by critical alert
                }

                int v = graph.getStopIndexOrThrow(edge.getDestination().getStopCode());
                double transferPenalty = (current.currentLine != null
                && !current.currentLine.equalsIgnoreCase(edge.getLineName()))
                ? TRANSFER_PENALTY_MINUTES : 0.0;
                
                double tentativeG = current.gCost + edge.getTravelTimeMinutes() + transferPenalty + alertPenalty;

                if (tentativeG < bestG[v]) {
                    bestG[v] = tentativeG;
                    parentRoute[v] = edge;
                    double h = estimateRemainingMinutes(edge.getDestination(), goalStop);
                    openSet.insert(new AStarNode(v, tentativeG, tentativeG + h, edge.getLineName()));
                }
            }
        }
        return new PathResult(new LinkedList<>(), 0.0, 0.0, 0);
    }

    private static double estimateRemainingMinutes(Stop from, Stop to) {
        return from.distanceTo(to) / AVERAGE_SPEED_KM_PER_MIN;
    }

    private static double computeAlertPenalty(Route edge, List<ServiceAlert> activeAlerts) {
        if (activeAlerts == null || activeAlerts.isEmpty()) {
            return 0.0;
        }
        double totalPenalty = 0.0;
        String routeCode = edge.getRouteCode();
        String destStopCode = edge.getDestination().getStopCode();

        for (ServiceAlert alert : activeAlerts) {
            if (alert == null) continue;
            String target = alert.getTargetCode();
            if (target.equalsIgnoreCase(routeCode) || target.equalsIgnoreCase(destStopCode)) {
                if (alert.isBlocksTraffic()) {
                    return Double.POSITIVE_INFINITY;
                }
                totalPenalty += alert.getDelayPenaltyMinutes();
            }
        }
        return totalPenalty;
    }

    private static PathResult reconstructPath(TransitGraph graph, int startIdx, int endIdx,
                                              Route[] parentRoute, List<ServiceAlert> activeAlerts) {
        LinkedList<Route> path = new LinkedList<>();
        double totalDist = 0.0;
        double totalTime = 0.0;
        int transfers = 0;

        int curr = endIdx;
        while (curr != startIdx) {
            Route edge = parentRoute[curr];
            if (edge == null) {
                return new PathResult(new LinkedList<>(), 0.0, 0.0, 0);
            }
            path.addFirst(edge);
            curr = graph.getStopIndexOrThrow(edge.getSource().getStopCode());
        }

        String prevLine = null;
        for (Route r : path) {
            totalDist += r.getDistanceKm();
            totalTime += r.getTravelTimeMinutes() + computeAlertPenalty(r, activeAlerts);
            if (prevLine != null && !prevLine.equalsIgnoreCase(r.getLineName())) {
                transfers++;
                totalTime += TRANSFER_PENALTY_MINUTES;
            }
            prevLine = r.getLineName();
        }

        return new PathResult(path, totalDist, totalTime, transfers);
    }

    private static void validateGraphAndStops(TransitGraph graph, String startCode, String endCode) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }

        if (startCode == null || endCode == null) {
            throw new IllegalArgumentException("Start and end stop codes cannot be null.");
        }
    }
}