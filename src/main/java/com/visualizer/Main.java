package com.visualizer;

import com.formdev.flatlaf.FlatDarculaLaf;
import com.visualizer.ui.MainFrame;

import javax.swing.*;

/**
 * Main entry point for the Java Algorithm Visualizer application.
 */
public class Main {
    public static void main(String[] args) {
        // Set the FlatLaf Dark Theme before initializing any UI components
        try {
            UIManager.setLookAndFeel(new FlatDarculaLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf dark theme");
        }

        // Ensure UI creation is executed on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
