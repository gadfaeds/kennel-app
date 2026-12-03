package com.kennel.stays.ui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Temporary class to try the Stays module alone. Delete it when the MainFrame is ready. */
public class StaysTestMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Stays module - test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new StaysModulePanel());
            frame.setSize(1000, 650);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
