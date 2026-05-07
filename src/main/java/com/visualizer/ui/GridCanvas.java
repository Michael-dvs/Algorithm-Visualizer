package com.visualizer.ui;

import com.visualizer.model.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

/**
 * Custom JPanel for rendering the algorithm grid.
 * Handles drawing nodes, paths, and walls with modern neon colors.
 */
public class GridCanvas extends JPanel {

    // Define colors according to the aesthetic design
    private static final Color BG_COLOR = new Color(30, 30, 30); // Charcoal dark background
    private static final Color GRID_COLOR = new Color(50, 50, 50); // Faint grid lines
    private static final Color WALL_COLOR = new Color(255, 165, 0); // Vibrant orange walls
    private static final Color PATH_COLOR = new Color(0, 255, 255); // Neon electric blue
    private static final Color VISITED_COLOR = new Color(20, 100, 150); // Deep cyan for trails
    private static final Color START_COLOR = new Color(50, 205, 50); // Lime green
    private static final Color END_COLOR = new Color(220, 20, 60); // Crimson red

    private int rows = 30;
    private int cols = 35;
    private int cellSize = 25;
    private Node[][] grid;
    
    private Node startNode;
    private Node endNode;

    public GridCanvas() {
        setBackground(BG_COLOR);
        initGrid(rows, cols);
        
        // Add mouse listeners for drawing walls
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouse(e);
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouse(e);
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    /**
     * Initializes a clean grid with start and end points.
     */
    public void initGrid(int r, int c) {
        this.rows = r;
        this.cols = c;
        grid = new Node[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = new Node(j, i); // x=col, y=row
            }
        }
        
        // Default start and end nodes
        startNode = grid[rows / 2][5];
        startNode.setState(Node.State.START);
        
        endNode = grid[rows / 2][cols - 6];
        endNode.setState(Node.State.END);
        repaint();
    }

    /**
     * Generates a random maze/obstacles using a simple randomized approach.
     */
    public void generateRandomMap() {
        Random rand = new Random();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Node n = grid[i][j];
                n.reset(); // clear everything
                if (n != startNode && n != endNode) {
                    if (rand.nextDouble() < 0.30) { // 30% chance to be a wall
                        n.setState(Node.State.WALL);
                    } else {
                        n.setState(Node.State.UNVISITED);
                    }
                }
            }
        }
        repaint();
    }

    /**
     * Resets the board logic (visited nodes, paths) but KEEPS the walls.
     */
    public void resetBoard() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j].reset();
            }
        }
        startNode.setState(Node.State.START);
        endNode.setState(Node.State.END);
        repaint();
    }

    /**
     * Handles user drawing walls or erasing them.
     */
    private void handleMouse(MouseEvent e) {
        int col = e.getX() / cellSize;
        int row = e.getY() / cellSize;
        
        if (row >= 0 && row < rows && col >= 0 && col < cols) {
            Node n = grid[row][col];
            // Don't overwrite start/end points
            if (n == startNode || n == endNode) return;

            if (SwingUtilities.isLeftMouseButton(e)) {
                n.setState(Node.State.WALL);
            } else if (SwingUtilities.isRightMouseButton(e)) {
                n.setState(Node.State.UNVISITED); // Erase
            }
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Enable anti-aliasing for smoother lines
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw cells based on state
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Node n = grid[i][j];
                int x = j * cellSize;
                int y = i * cellSize;

                switch (n.getState()) {
                    case WALL: 
                        g2d.setColor(WALL_COLOR); 
                        g2d.fillRect(x, y, cellSize, cellSize); 
                        break;
                    case VISITED: 
                        g2d.setColor(VISITED_COLOR); 
                        g2d.fillRect(x, y, cellSize, cellSize); 
                        break;
                    case PATH: 
                        g2d.setColor(PATH_COLOR); 
                        g2d.fillRect(x, y, cellSize, cellSize); 
                        
                        // Add glowing circle in the middle of path cells for extra aesthetic
                        g2d.setColor(Color.WHITE);
                        g2d.fillOval(x + cellSize/2 - 2, y + cellSize/2 - 2, 4, 4);
                        break;
                    case START: 
                        g2d.setColor(START_COLOR); 
                        g2d.fillOval(x + 2, y + 2, cellSize - 4, cellSize - 4); 
                        break;
                    case END: 
                        g2d.setColor(END_COLOR); 
                        g2d.fillOval(x + 2, y + 2, cellSize - 4, cellSize - 4); 
                        break;
                    case UNVISITED: 
                        break;
                }
                
                // Draw grid lines on top
                g2d.setColor(GRID_COLOR);
                g2d.drawRect(x, y, cellSize, cellSize);
            }
        }
    }

    // Getters for the algorithm class
    public Node[][] getGrid() { return grid; }
    public Node getStartNode() { return startNode; }
    public Node getEndNode() { return endNode; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
}
