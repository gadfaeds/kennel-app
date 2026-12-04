package com.kennel.app;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;

/**
 * Main window: one tab per module.
 * Modules are loaded by class name, so this class compiles even if a teammate's module
 * is not in the project yet. When the module exists, it appears automatically.
 */
public class MainFrame extends JFrame {

    public MainFrame(LoggedUser user) {
        super("Kennel - " + user.username() + " (" + user.roleName() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dogs", loadModule("com.kennel.dogs.DogsModulePanel"));
        tabs.addTab("Stays and payments", loadModule("com.kennel.stays.ui.StaysModulePanel"));
        tabs.addTab("People and adoptions", loadModule("com.kennel.people.ui.PeopleModulePanel"));

        add(tabs, BorderLayout.CENTER);
        setSize(1200, 750);
        setLocationRelativeTo(null);
    }

    /** Creates the module panel from its class name, or a placeholder if it cannot be loaded. */
    private JComponent loadModule(String className) {
        try {
            Object panel = Class.forName(className).getDeclaredConstructor().newInstance();
            return (JComponent) panel;
        } catch (ClassNotFoundException e) {
            return placeholder("Module not available yet: " + className);
        } catch (ReflectiveOperationException | ClassCastException e) {
            e.printStackTrace();   // the class exists but it failed while opening
            return placeholder("Module failed to load: " + className + " (see the console)");
        }
    }

    private JPanel placeholder(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(message, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }
}
