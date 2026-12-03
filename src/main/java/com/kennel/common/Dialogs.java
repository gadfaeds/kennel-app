package com.kennel.common;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Small helpers to show messages to the user. */
public final class Dialogs {

    private Dialogs() {
    }

    public static void error(Component parent, Throwable e) {
        String message = (e instanceof IllegalArgumentException || e instanceof IllegalStateException)
                ? e.getMessage()
                : "Database error: " + e.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}