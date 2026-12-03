package com.kennel.dogs;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

/**
 * Entry point of the Dogs module. The main window only needs to add this panel.
 * Add more tabs here later (for example the "Available dogs" report).
 */
public class DogsModulePanel extends JPanel {

    public DogsModulePanel() {
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dogs", new DogsPanel());
        tabs.addTab("Available dogs report", new AvailableDogsReportPanel());

        add(tabs, BorderLayout.CENTER);
    }
}
