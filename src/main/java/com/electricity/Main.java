package com.electricity;

import com.electricity.gui.BillGeneratorGUI;

import javax.swing.*;

/**
 * Main application entry point for the Electricity Bill Generator.
 */
public class Main {
    public static void main(String[] args) {
        // Set Look and Feel to Nimbus for a modern base UI look
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Fallback to cross-platform Look and Feel if Nimbus is not available
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("Failed to initialize Look and Feel: " + ex.getMessage());
            }
        }

        // Launch the application window on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                BillGeneratorGUI gui = new BillGeneratorGUI();
                gui.setVisible(true);
            } catch (Exception e) {
                System.err.println("Error launching GUI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
