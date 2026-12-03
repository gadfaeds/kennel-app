package com.kennel.dogs;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Test launcher: opens only the Dogs module so it can be tested without the main window.
 */
public class DogsModuleMain {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // If the system look and feel fails, Swing uses the default one
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Dogs module");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new DogsModulePanel());
            frame.setSize(1150, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
