package com.kennel.app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point of the whole application. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // If the system look and feel fails, Swing uses the default one
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
