package com.visualizer.algorithm;

import com.visualizer.model.Node;
import com.visualizer.ui.GridCanvas;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * A* Search implementation.
 * Extremely efficient, uses a heuristic (Manhattan distance) to guide the search towards the end node.
 */
public class AStar implements PathfindingAlgorithm {

    private Node[][] grid;
    private Node startNode;
    private Node endNode;
    private GridCanvas canvas;
    
    private PriorityQueue<Node> openSet;
    private Node current;
    private boolean pathFound = false;
    private int pathLength = 0;
    private int visitedCount = 0;

    public AStar(Node[][] grid, Node startNode, Node endNode, GridCanvas canvas) {
        this.grid = grid;
        this.startNode = startNode;
        this.endNode = endNode;
        this.canvas = canvas;
        
        // Priority based on fCost = gCost (distance) + hCost (heuristic)
        this.openSet = new PriorityQueue<>((n1, n2) -> {
            int f1 = n1.getDistance() + getHeuristic(n1, endNode);
            int f2 = n2.getDistance() + getHeuristic(n2, endNode);
            if (f1 == f2) {
                // Tie breaker: prefer nodes that are closer to the target
                return Integer.compare(getHeuristic(n1, endNode), getHeuristic(n2, endNode));
            }
            return Integer.compare(f1, f2);
        });
    }

    private int getHeuristic(Node a, Node b) {
        // Manhattan distance formula
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    @Override
    public void initialize() {
        visitedCount = 0;
        startNode.setDistance(0);
        openSet.add(startNode);
        current = startNode;
    }

    @Override
    public boolean step() {
        if (openSet.isEmpty()) {
            return true; // Failed
        }

        current = openSet.poll();
        visitedCount++;

        if (current.isWall()) return false;

        if (current == endNode) {
            pathFound = true;
            reconstructPath();
            return true; // Done
        }

        if (current != startNode) {
            current.setState(Node.State.VISITED);
        }

        int r = current.getY();
        int c = current.getX();
        List<Node> neighbors = new ArrayList<>();

        if (r > 0) neighbors.add(grid[r - 1][c]); // Up
        if (r < canvas.getRows() - 1) neighbors.add(grid[r + 1][c]); // Down
        if (c > 0) neighbors.add(grid[r][c - 1]); // Left
        if (c < canvas.getCols() - 1) neighbors.add(grid[r][c + 1]); // Right

        for (Node neighbor : neighbors) {
            if (!neighbor.isWall() && neighbor.getState() != Node.State.VISITED) {
                int tentativeG = current.getDistance() + 1; // All edges weight 1
                
                if (tentativeG < neighbor.getDistance()) {
                    neighbor.setDistance(tentativeG);
                    neighbor.setPrevious(current);
                    
                    if (openSet.contains(neighbor)) {
                        openSet.remove(neighbor);
                    }
                    openSet.add(neighbor);
                }
            }
        }
        
        canvas.repaint();
        return false;
    }

    private void reconstructPath() {
        Node temp = endNode.getPrevious();
        while (temp != null && temp != startNode) {
            temp.setState(Node.State.PATH);
            temp = temp.getPrevious();
            pathLength++;
        }
        canvas.repaint();
    }

    @Override public Node getCurrent() { return current; }
    @Override public boolean isPathFound() { return pathFound; }
    @Override public int getPathLength() { return pathLength; }
    @Override public int getVisitedCount() { return visitedCount; }
}
