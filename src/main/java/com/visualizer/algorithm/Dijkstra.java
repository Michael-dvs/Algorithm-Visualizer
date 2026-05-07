package com.visualizer.algorithm;

import com.visualizer.model.Node;
import com.visualizer.ui.GridCanvas;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Implementation of Dijkstra's Pathfinding Algorithm.
 * Uses a SwingWorker or manual timer stepping to allow the UI to update during execution.
 */
public class Dijkstra implements PathfindingAlgorithm {

    private Node[][] grid;
    private Node startNode;
    private Node endNode;
    private GridCanvas canvas;
    
    // Priority queue to get the node with the shortest distance
    private PriorityQueue<Node> openSet;

    private Node current;
    private boolean pathFound = false;
    private int pathLength = 0;
    private int visitedCount = 0;

    public Dijkstra(Node[][] grid, Node startNode, Node endNode, GridCanvas canvas) {
        this.grid = grid;
        this.startNode = startNode;
        this.endNode = endNode;
        this.canvas = canvas;
        
        // Custom comparator for priority queue based on node distance
        this.openSet = new PriorityQueue<>((node1, node2) -> Integer.compare(node1.getDistance(), node2.getDistance()));
    }

    /**
     * Initializes the algorithm state.
     */
    public void initialize() {
        visitedCount = 0;
        startNode.setDistance(0);
        openSet.add(startNode);
        current = startNode;
    }

    /**
     * Performs a single step of the algorithm.
     * This allows us to animate the process step-by-step in the UI.
     * 
     * @return true if the algorithm is finished (found path or no path), false otherwise.
     */
    public boolean step() {
        if (openSet.isEmpty()) {
            return true; // Algorithm finished (failed, no path)
        }

        current = openSet.poll();
        visitedCount++;

        // Safety check, shouldn't evaluate walls
        if (current.isWall()) return false;

        // Reached the target
        if (current == endNode) {
            pathFound = true;
            reconstructPath();
            return true; // Algorithm finished (success)
        }

        // Mark as visited so UI updates it to cyan
        if (current != startNode) {
            current.setState(Node.State.VISITED);
        }
        
        // Check surrounding neighbors (Up, Down, Left, Right)
        int r = current.getY(); // Y is row
        int c = current.getX(); // X is col
        List<Node> neighbors = new ArrayList<>();

        if (r > 0) neighbors.add(grid[r - 1][c]); // Up
        if (r < canvas.getRows() - 1) neighbors.add(grid[r + 1][c]); // Down
        if (c > 0) neighbors.add(grid[r][c - 1]); // Left
        if (c < canvas.getCols() - 1) neighbors.add(grid[r][c + 1]); // Right

        // Update distances for neighbors
        for (Node neighbor : neighbors) {
            if (!neighbor.isWall() && neighbor.getState() != Node.State.VISITED) {
                // In a simple grid, every move costs 1
                int tentativeDistance = current.getDistance() + 1; 
                
                if (tentativeDistance < neighbor.getDistance()) {
                    neighbor.setDistance(tentativeDistance);
                    neighbor.setPrevious(current);
                    
                    // PriorityQueue doesn't automatically re-sort if values change, 
                    // so we remove and re-add to update its position
                    if (openSet.contains(neighbor)) {
                        openSet.remove(neighbor);
                    }
                    openSet.add(neighbor);
                }
            }
        }
        
        // Repaint the canvas to show progress
        canvas.repaint();

        return false; // Algorithm not finished yet
    }

    /**
     * Traces back from the end node to start node to mark the final path.
     */
    private void reconstructPath() {
        Node temp = endNode.getPrevious();
        while (temp != null && temp != startNode) {
            temp.setState(Node.State.PATH); // Set to PATH for neon blue rendering
            temp = temp.getPrevious();
            pathLength++;
        }
        canvas.repaint();
    }

    public Node getCurrent() { return current; }
    public boolean isPathFound() { return pathFound; }
    public int getPathLength() { return pathLength; }
    public int getVisitedCount() { return visitedCount; }
}
