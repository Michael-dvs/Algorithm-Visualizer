package com.visualizer.algorithm;

import com.visualizer.model.Node;
import com.visualizer.ui.GridCanvas;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Depth-First Search (DFS) implementation.
 * Uses a Stack (LIFO) to dive deep into paths. Does NOT guarantee the shortest path.
 */
public class DFS implements PathfindingAlgorithm {

    private Node[][] grid;
    private Node startNode;
    private Node endNode;
    private GridCanvas canvas;
    
    private Stack<Node> stack;
    private Node current;
    private boolean pathFound = false;
    private int pathLength = 0;
    private int visitedCount = 0;

    public DFS(Node[][] grid, Node startNode, Node endNode, GridCanvas canvas) {
        this.grid = grid;
        this.startNode = startNode;
        this.endNode = endNode;
        this.canvas = canvas;
        this.stack = new Stack<>();
    }

    @Override
    public void initialize() {
        visitedCount = 0;
        stack.push(startNode);
        current = startNode;
    }

    @Override
    public boolean step() {
        if (stack.isEmpty()) {
            return true; // Algorithm finished (failed)
        }

        current = stack.pop();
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

        // Add to stack in specific order. Stack pops last-in first, so the last added is evaluated first.
        if (r < canvas.getRows() - 1) neighbors.add(grid[r + 1][c]); // Down
        if (c < canvas.getCols() - 1) neighbors.add(grid[r][c + 1]); // Right
        if (c > 0) neighbors.add(grid[r][c - 1]); // Left
        if (r > 0) neighbors.add(grid[r - 1][c]); // Up

        for (Node neighbor : neighbors) {
            if (!neighbor.isWall() && neighbor.getState() != Node.State.VISITED && !stack.contains(neighbor)) {
                neighbor.setPrevious(current);
                stack.push(neighbor);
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
