package com.visualizer.algorithm;

import com.visualizer.model.Node;

/**
 * Common interface for all pathfinding algorithms.
 * Allows the visualizer to easily swap and run any algorithm through a generic loop.
 */
public interface PathfindingAlgorithm {
    
    /** Initializes the algorithm (e.g., adding the start node to the queue) */
    void initialize();
    
    /** 
     * Performs a single step of the algorithm for visualization.
     * @return true if the algorithm has finished (either found the path or failed), false otherwise.
     */
    boolean step();
    
    /** Returns the currently evaluated node */
    Node getCurrent();
    
    /** Returns whether a path was successfully found */
    boolean isPathFound();
    
    /** Returns the total length of the final path */
    int getPathLength();
    
    /** Returns the number of nodes evaluated so far */
    int getVisitedCount();
}
