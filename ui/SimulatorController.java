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

public class SimulatorController {

    private final TransitGraph graph;
    private final Stack<RouteChangeAction> undoStack;
    private final MinHeap<ServiceAlert> alertHeap;
    private final BinarySearchTree<String, Passenger> passengerIndex;
    private final List<TimetableRecord> timetableList;

    private int simulatedMinutes = 480; //08:00 AM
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
private void seedSampleData() {
        //Euclidean heuristic...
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




