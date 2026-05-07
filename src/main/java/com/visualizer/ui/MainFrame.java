package com.visualizer.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window (JFrame).
 * Sets up the main layout and holds the GridCanvas and ControlPanel.
 */
public class MainFrame extends JFrame {

    private GridCanvas gridCanvas;
    private ControlPanel controlPanel;

    public MainFrame() {
        setTitle("Java Algorithm Visualizer v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null); // Center the window on screen

        // Initialize main layout
        setLayout(new BorderLayout());

        // Initialize the canvas (left side)
        gridCanvas = new GridCanvas();
        add(gridCanvas, BorderLayout.CENTER);

        // Initialize the control panel (right side)
        controlPanel = new ControlPanel(gridCanvas);
        
        // Add a modern dark border between canvas and controls
        controlPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(60, 63, 65)));
        add(controlPanel, BorderLayout.EAST);
    }
}
