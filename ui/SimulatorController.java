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
