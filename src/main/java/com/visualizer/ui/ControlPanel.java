package com.visualizer.ui;

import com.visualizer.algorithm.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class ControlPanel extends JPanel {

    private GridCanvas canvas;
    
    // Logic controllers
    private PathfindingAlgorithm currentAlgorithm;
    private Timer timer; 
    private JComboBox<String> algoSelect;
    
    // Statistics Labels
    private JLabel lblAlgoName;
    private JLabel lblExecTime;
    private JLabel lblNodesVisited;
    private JLabel lblPathLength;
    private JLabel lblComparison;

    // Time tracking
    private long accumulatedTimeNano = 0;
    
    // Comparison tracking
    private String lastAlgorithm = "";
    private long lastExecTime = 0;

    public ControlPanel(GridCanvas canvas) {
        this.canvas = canvas;
        
        setPreferredSize(new Dimension(320, 0));
        setLayout(new BorderLayout());
        setBackground(new Color(43, 45, 48)); // Darcula bg

        // -- MAIN CONTENT PANEL (GridBagLayout) --
        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        content.setBackground(new Color(43, 45, 48));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 15, 0); // Spacing
        gbc.weightx = 1.0;

        // 1. Title
        JLabel titleLabel = new JLabel("Controls & Algorithms", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 0;
        content.add(titleLabel, gbc);

        // 2. Algorithm Selection
        String[] algorithms = {"Dijkstra's Algorithm", "A* Search", "Breadth-First Search (BFS)", "Depth-First Search (DFS)"};
        algoSelect = new JComboBox<>(algorithms);
        gbc.gridy = 1;
        content.add(new JLabel("Select Algorithm:"), gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        content.add(algoSelect, gbc);

        // 3. Sliders Panel (Titled Border)
        JPanel sliderPanel = new JPanel(new GridLayout(4, 1, 0, 5));
        sliderPanel.setBackground(new Color(43, 45, 48));
        TitledBorder tb = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(70, 73, 75)), "Settings");
        tb.setTitleColor(Color.LIGHT_GRAY);
        sliderPanel.setBorder(BorderFactory.createCompoundBorder(tb, new EmptyBorder(10, 10, 10, 10)));
        
        JLabel speedLbl = new JLabel("Animation Speed:");
        JSlider speedSlider = new JSlider(1, 100, 80);
        speedSlider.setBackground(new Color(43, 45, 48));
        
        JLabel sizeLbl = new JLabel("Grid Size (Coming Soon):");
        JSlider sizeSlider = new JSlider(10, 50, 30);
        sizeSlider.setBackground(new Color(43, 45, 48));
        sizeSlider.setEnabled(false); // Disable for now to keep it simple

        sliderPanel.add(speedLbl);
        sliderPanel.add(speedSlider);
        sliderPanel.add(sizeLbl);
        sliderPanel.add(sizeSlider);
        
        gbc.gridy = 3;
        content.add(sliderPanel, gbc);

        // 4. Action Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBackground(new Color(43, 45, 48));
        
        JButton startBtn = createStyledButton("Start", new Color(40, 167, 69)); // Green
        JButton pauseBtn = createStyledButton("Pause", new Color(255, 193, 7)); // Yellow
        pauseBtn.setForeground(Color.BLACK);
        JButton resetBtn = createStyledButton("Reset", new Color(220, 53, 69)); // Red
        JButton genMapBtn = createStyledButton("Gen Map", new Color(0, 123, 255)); // Blue
        
        buttonPanel.add(startBtn);
        buttonPanel.add(pauseBtn);
        buttonPanel.add(resetBtn);
        buttonPanel.add(genMapBtn);
        
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 0, 20, 0);
        content.add(buttonPanel, gbc);

        add(content, BorderLayout.NORTH);

        // -- LIVE STATISTICS PANEL --
        JPanel statsPanel = new JPanel(new GridLayout(5, 1, 5, 10));
        statsPanel.setBackground(new Color(30, 32, 34)); // Slightly darker for contrast
        TitledBorder statsBorder = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0, 255, 255)), "Live Statistics");
        statsBorder.setTitleColor(new Color(0, 255, 255));
        statsPanel.setBorder(BorderFactory.createCompoundBorder(statsBorder, new EmptyBorder(15, 15, 15, 15)));

        lblAlgoName = new JLabel("Algorithm: None");
        lblExecTime = new JLabel("Execution Time: 0.000 ms");
        lblNodesVisited = new JLabel("Nodes Visited: 0");
        lblPathLength = new JLabel("Path Length: 0");
        lblComparison = new JLabel("Comparison: N/A");
        lblComparison.setForeground(new Color(255, 165, 0)); // Orange highlight

        statsPanel.add(lblAlgoName);
        statsPanel.add(lblExecTime);
        statsPanel.add(lblNodesVisited);
        statsPanel.add(lblPathLength);
        statsPanel.add(lblComparison);

        add(statsPanel, BorderLayout.CENTER);


        // --- LOGIC AND LISTENERS ---

        timer = new Timer(100 - speedSlider.getValue(), e -> {
            if (currentAlgorithm != null) {
                // Measure exact compute time of this single step (ignoring UI lag)
                long startTime = System.nanoTime();
                boolean finished = currentAlgorithm.step();
                long endTime = System.nanoTime();
                accumulatedTimeNano += (endTime - startTime);

                // Update UI asynchronously (non-blocking)
                SwingUtilities.invokeLater(() -> {
                    lblNodesVisited.setText("Nodes Visited: " + currentAlgorithm.getVisitedCount());
                    lblExecTime.setText(String.format("Execution Time: %.3f ms", accumulatedTimeNano / 1_000_000.0));
                });

                if (finished) {
                    timer.stop();
                    SwingUtilities.invokeLater(() -> {
                        if (currentAlgorithm.isPathFound()) {
                            lblPathLength.setText("Path Length: " + currentAlgorithm.getPathLength());
                            updateComparison(accumulatedTimeNano, (String) algoSelect.getSelectedItem());
                        } else {
                            lblPathLength.setText("Path Length: (No Path)");
                        }
                    });
                }
            }
        });

        speedSlider.addChangeListener(e -> {
            int delay = Math.max(1, 100 - speedSlider.getValue());
            timer.setDelay(delay);
        });

        startBtn.addActionListener(e -> {
            canvas.resetBoard(); 
            String selected = (String) algoSelect.getSelectedItem();
            
            if (selected.equals("A* Search")) {
                currentAlgorithm = new AStar(canvas.getGrid(), canvas.getStartNode(), canvas.getEndNode(), canvas);
            } else if (selected.equals("Breadth-First Search (BFS)")) {
                currentAlgorithm = new BFS(canvas.getGrid(), canvas.getStartNode(), canvas.getEndNode(), canvas);
            } else if (selected.equals("Depth-First Search (DFS)")) {
                currentAlgorithm = new DFS(canvas.getGrid(), canvas.getStartNode(), canvas.getEndNode(), canvas);
            } else {
                currentAlgorithm = new Dijkstra(canvas.getGrid(), canvas.getStartNode(), canvas.getEndNode(), canvas);
            }
            
            currentAlgorithm.initialize();
            
            // Reset Stats for new run
            accumulatedTimeNano = 0;
            lblAlgoName.setText("Algorithm: " + selected);
            lblNodesVisited.setText("Nodes Visited: 0");
            lblExecTime.setText("Execution Time: 0.000 ms");
            lblPathLength.setText("Path Length: Calculating...");
            
            timer.start();
        });

        pauseBtn.addActionListener(e -> {
            if (timer.isRunning()) {
                timer.stop();
            } else if (currentAlgorithm != null) {
                timer.start();
            }
        });

        resetBtn.addActionListener(e -> {
            timer.stop();
            canvas.resetBoard();
            currentAlgorithm = null;
            lblAlgoName.setText("Algorithm: None");
            lblNodesVisited.setText("Nodes Visited: 0");
            lblExecTime.setText("Execution Time: 0.000 ms");
            lblPathLength.setText("Path Length: 0");
        });

        genMapBtn.addActionListener(e -> {
            timer.stop();
            canvas.generateRandomMap();
            resetBtn.doClick(); // Reset logic when map changes
        });
    }

    /**
     * Helper method to create modern-looking flat buttons with FlatLaf styling.
     */
    private JButton createStyledButton(String text, Color bg) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // FlatLaf specific property for rounded corners
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    /**
     * Calculates and updates the percentage difference between algorithms.
     */
    private void updateComparison(long currentExecTime, String currentAlgoName) {
        if (!lastAlgorithm.isEmpty() && !lastAlgorithm.equals(currentAlgoName) && lastExecTime > 0) {
            long diff = lastExecTime - currentExecTime;
            double percent = (Math.abs((double) diff) / (double) lastExecTime) * 100.0;
            
            if (diff > 0) {
                // current is faster (took less time)
                lblComparison.setText(String.format("Comparison: %.1f%% faster than %s", percent, lastAlgorithm));
                lblComparison.setForeground(new Color(50, 205, 50)); // Lime Green
            } else {
                // current is slower
                lblComparison.setText(String.format("Comparison: %.1f%% slower than %s", percent, lastAlgorithm));
                lblComparison.setForeground(new Color(220, 53, 69)); // Crimson Red
            }
        } else {
            lblComparison.setText("Comparison: N/A");
            lblComparison.setForeground(new Color(255, 165, 0)); // Orange
        }
        
        // Save for next run
        lastAlgorithm = currentAlgoName;
        lastExecTime = currentExecTime;
    }
}
