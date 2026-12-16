package structures;

import model.Route;
import model.Stop;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Directed weighted graph representing the transit network.
 * Uses ArrayList-backed adjacency lists for O(1) indexed vertex access
 * and CustomBST for O(log V) stopCode-to-index resolution.
 */
public class TransitGraph {

    private final List<Stop> vertices;
    private final List<List<Route>> adjacencyList;
    private final BinarySearchTree<String, Integer> stopIndexMap;
    private final BinarySearchTree<String, Route> routeIndexMap;

    public TransitGraph() {
        this.vertices = new ArrayList<>();
        this.adjacencyList = new ArrayList<>();
        this.stopIndexMap = new BinarySearchTree<>();
        this.routeIndexMap = new BinarySearchTree<>();
    }

    // --- Vertex (Stop) Operations ---

    /**
     * Adds a new Stop vertex to the graph.
     * Time: O(log V) average due to CustomBST insertion.
     */
    public void addStop(Stop stop) {
        if (stop == null) {
            throw new IllegalArgumentException("Stop cannot be null.");
        }
        String code = stop.getStopCode();
        if (stopIndexMap.containsKey(code)) {
            throw new IllegalArgumentException("Stop already exists in graph: " + code);
        }

        int newIndex = vertices.size();
        vertices.add(stop);
        adjacencyList.add(new ArrayList<>());
        stopIndexMap.insert(code, newIndex);
    }

    /**
     * Removes a Stop vertex and all incoming/outgoing Route edges connected to it.
     * Re-indexes remaining vertices in the BST in O(V log V) time.
     */
    public Stop removeStop(String stopCode) {
        int indexToRemove = getStopIndexOrThrow(stopCode);
        Stop removedStop = vertices.get(indexToRemove);

        // 1. Remove all outgoing routes from routeIndexMap
        for (Route outgoing : adjacencyList.get(indexToRemove)) {
            if (routeIndexMap.containsKey(outgoing.getRouteCode())) {
                routeIndexMap.delete(outgoing.getRouteCode());
            }
        }

        // 2. Remove all incoming routes pointing to this stop from other adjacency lists
        for (int i = 0; i < adjacencyList.size(); i++) {
            if (i == indexToRemove) continue;
            List<Route> edges = adjacencyList.get(i);
            for (int j = edges.size() - 1; j >= 0; j--) {
                Route edge = edges.get(j);
                if (edge.getDestination().equals(removedStop)) {
                    edges.remove(j);
                    if (routeIndexMap.containsKey(edge.getRouteCode())) {
                        routeIndexMap.delete(edge.getRouteCode());
                    }
                }
            }
        }

        // 3. Remove vertex and rebuild index map
        vertices.remove(indexToRemove);
        adjacencyList.remove(indexToRemove);
        rebuildStopIndexMap();

        return removedStop;
    }

    private void rebuildStopIndexMap() {
        stopIndexMap.clear();
        for (int i = 0; i < vertices.size(); i++) {
            stopIndexMap.insert(vertices.get(i).getStopCode(), i);
        }
    }

    // --- Edge (Route) Operations ---

    /**
     * Adds a directed Route edge between two existing stops in the graph.
     * Time: O(log V + log E) average.
     */
    public void addRoute(Route route) {
        if (route == null) {
            throw new IllegalArgumentException("Route cannot be null.");
        }
        String routeCode = route.getRouteCode();
        if (routeIndexMap.containsKey(routeCode)) {
            throw new IllegalArgumentException("Route already exists in graph: " + routeCode);
        }

        int srcIndex = getStopIndexOrThrow(route.getSource().getStopCode());
        getStopIndexOrThrow(route.getDestination().getStopCode()); // Validate destination exists

        adjacencyList.get(srcIndex).add(route);
        routeIndexMap.insert(routeCode, route);
    }

    /**
     * Removes a Route edge by its unique routeCode.
     * Time: O(log E + out-degree(source)).
     */
    public Route removeRoute(String routeCode) {
        if (routeCode == null || routeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Route code cannot be null or empty.");
        }
        String normalized = routeCode.trim().toUpperCase();
        Route route = routeIndexMap.search(normalized);
        if (route == null) {
            throw new NoSuchElementException("Route not found in graph: " + normalized);
        }

        int srcIndex = getStopIndexOrThrow(route.getSource().getStopCode());
        adjacencyList.get(srcIndex).remove(route);
        routeIndexMap.delete(normalized);
        return route;
    }

    // --- Fast Lookups & Graph Accessors (For GraphAlgorithms) ---

    public Stop getStop(String stopCode) {
        Integer index = getStopIndex(stopCode);
        return (index == null) ? null : vertices.get(index);
    }

    public Stop getStopByIndex(int index) {
        if (index < 0 || index >= vertices.size()) {
            throw new IndexOutOfBoundsException("Vertex index out of bounds: " + index);
        }
        return vertices.get(index);
    }

    public Integer getStopIndex(String stopCode) {
        if (stopCode == null || stopCode.trim().isEmpty()) {
            return null;
        }
        return stopIndexMap.search(stopCode.trim().toUpperCase());
    }

    public int getStopIndexOrThrow(String stopCode) {
        Integer index = getStopIndex(stopCode);
        if (index == null) {
            throw new NoSuchElementException("Stop not found in graph: " + stopCode);
        }
        return index;
    }

    public Route getRoute(String routeCode) {
        if (routeCode == null || routeCode.trim().isEmpty()) {
            return null;
        }
        return routeIndexMap.search(routeCode.trim().toUpperCase());
    }

    public boolean containsStop(String stopCode) {
        return getStopIndex(stopCode) != null;
    }

    public boolean containsRoute(String routeCode) {
        return getRoute(routeCode) != null;
    }

    /**
     * Returns all outgoing routes from the stop at the given vertex index.
     */
    public List<Route> getOutgoingRoutes(int vertexIndex) {
        if (vertexIndex < 0 || vertexIndex >= adjacencyList.size()) {
            throw new IndexOutOfBoundsException("Vertex index out of bounds: " + vertexIndex);
        }
        return Collections.unmodifiableList(adjacencyList.get(vertexIndex));
    }

    /**
     * Returns all outgoing routes from a stop identified by stopCode.
     */
    public List<Route> getOutgoingRoutes(String stopCode) {
        int index = getStopIndexOrThrow(stopCode);
        return Collections.unmodifiableList(adjacencyList.get(index));
    }

    public List<Stop> getAllStops() {
        return Collections.unmodifiableList(vertices);
    }

    public LinkedList<Stop> getSortedStopsByCode() {
        LinkedList<Stop> sorted = new LinkedList<>();
        for (Integer idx : stopIndexMap.inOrderValues()) {
            sorted.addLast(vertices.get(idx));
        }
        return sorted;
    }

    public LinkedList<Route> getSortedRoutesByCode() {
        return routeIndexMap.inOrderValues();
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int getEdgeCount() {
        return routeIndexMap.size();
    }

    public boolean isEmpty() {
        return vertices.isEmpty();
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "TransitGraph [Empty]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("TransitGraph (Stops: %d, Routes: %d)\n", getVertexCount(), getEdgeCount()));
        for (int i = 0; i < vertices.size(); i++) {
            Stop stop = vertices.get(i);
            sb.append("  ").append(stop.getStopCode()).append(" (").append(stop.getName()).append(") -> ");
            List<Route> edges = adjacencyList.get(i);
            if (edges.isEmpty()) {
                sb.append("[No outgoing routes]");
            } else {
                for (int j = 0; j < edges.size(); j++) {
                    Route r = edges.get(j);
                    sb.append(r.getDestination().getStopCode())
                      .append(" via ").append(r.getRouteCode())
                      .append(r.isOperational() ? "" : " [SUSPENDED]");
                    if (j < edges.size() - 1) {
                        sb.append(", ");
                    }
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
