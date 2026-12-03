package com.kennel.stays.ui;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

/** Entry point of the Stays module: assign, payments, kennels, stays and report tabs. */
public class StaysModulePanel extends JPanel {

    private final AssignPanel assignPanel = new AssignPanel(this::refreshAll);
    private final PaymentPanel paymentPanel = new PaymentPanel(this::refreshAll);
    private final KennelPanel kennelPanel = new KennelPanel(this::refreshAll);
    private final StayCrudPanel stayPanel = new StayCrudPanel(this::refreshAll);
    private final StayReportPanel reportPanel = new StayReportPanel();

    public StaysModulePanel() {
        super(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assign", assignPanel);
        tabs.addTab("Payments", paymentPanel);
        tabs.addTab("Kennels", kennelPanel);
        tabs.addTab("Stays", stayPanel);
        tabs.addTab("Report", reportPanel);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() instanceof Refreshable r) {
                r.refresh();
            }
        });

        add(tabs, BorderLayout.CENTER);
    }

    private void refreshAll() {
        assignPanel.refresh();
        paymentPanel.refresh();
        kennelPanel.refresh();
        stayPanel.refresh();
        reportPanel.refresh();
    }
}