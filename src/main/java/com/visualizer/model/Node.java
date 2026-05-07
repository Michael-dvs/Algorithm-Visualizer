package com.visualizer.model;

/**
 * Represents a single cell/node in the algorithm grid.
 */
public class Node {
    
    // Node states
    public enum State {
        UNVISITED,
        VISITED,
        WALL,
        START,
        END,
        PATH
    }

    private int x;
    private int y;
    private State state;
    
    // Properties for Dijkstra's
    private int distance;
    private Node previous;

    public Node(int x, int y) {
        this.x = x;
        this.y = y;
        this.state = State.UNVISITED;
        this.distance = Integer.MAX_VALUE; // Default to infinity
        this.previous = null;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }

    public int getDistance() { return distance; }
    public void setDistance(int distance) { this.distance = distance; }

    public Node getPrevious() { return previous; }
    public void setPrevious(Node previous) { this.previous = previous; }

    /**
     * Helper to easily check if this node is an obstacle.
     */
    public boolean isWall() {
        return state == State.WALL;
    }

    /**
     * Reset the node for a new algorithm run without removing walls.
     */
    public void reset() {
        if (state != State.WALL && state != State.START && state != State.END) {
            state = State.UNVISITED;
        }
        distance = Integer.MAX_VALUE;
        previous = null;
    }
}
