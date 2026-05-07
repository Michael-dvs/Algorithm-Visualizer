package com.visualizer.algorithm;

import com.visualizer.model.Node;
import com.visualizer.ui.GridCanvas;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Breadth-First Search (BFS) implementation.
 * Uses a FIFO Queue to guarantee the shortest path on an unweighted grid,
 * expanding evenly in all directions.
 */
public class BFS implements PathfindingAlgorithm {

    private Node[][] grid;
    private Node startNode;
    private Node endNode;
    private GridCanvas canvas;
    
    private Queue<Node> queue;
    private Node current;
    private boolean pathFound = false;
    private int pathLength = 0;
    private int visitedCount = 0;

    public BFS(Node[][] grid, Node startNode, Node endNode, GridCanvas canvas) {
        this.grid = grid;
        this.startNode = startNode;
        this.endNode = endNode;
        this.canvas = canvas;
        this.queue = new LinkedList<>();
    }

    @Override
    public void initialize() {
        visitedCount = 0;
        queue.add(startNode);
        startNode.setState(Node.State.VISITED); // Pre-mark as visited
        current = startNode;
    }

    @Override
    public boolean step() {
        if (queue.isEmpty()) {
            return true; // Algorithm finished (failed)
        }

        current = queue.poll();
        visitedCount++;

        if (current.isWall()) return false;

        if (current == endNode) {
            pathFound = true;
            reconstructPath();
            return true; // Success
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
            if (!neighbor.isWall() && neighbor.getState() != Node.State.VISITED && !queue.contains(neighbor)) {
                neighbor.setState(Node.State.VISITED); // Pre-mark to prevent duplicate additions to queue
                neighbor.setPrevious(current);
                queue.add(neighbor);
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
