package com.kennel.people.ui;

import com.kennel.people.service.AdoptionService;
import com.kennel.people.service.PersonService;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class PeopleModulePanel extends JPanel {

    private final PeoplePanel peoplePanel;
    private final AdoptionRequestsPanel requestsPanel;
    private final ApproveAdoptionPanel approveAdoptionPanel;
    private final AdoptionReportPanel reportPanel;

    public PeopleModulePanel() {
        setLayout(new BorderLayout());

        PersonService personService = new PersonService();
        AdoptionService adoptionService = new AdoptionService();

        // Keep sibling tabs synchronized when records change
        Runnable syncAllTabs = this::refreshAllTabs;

        peoplePanel = new PeoplePanel(personService, syncAllTabs);
        requestsPanel = new AdoptionRequestsPanel(adoptionService, personService, syncAllTabs);
        approveAdoptionPanel = new ApproveAdoptionPanel(adoptionService, personService, syncAllTabs);
        reportPanel = new AdoptionReportPanel(adoptionService);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("People", peoplePanel);
        tabbedPane.addTab("Adoption Requests", requestsPanel);
        tabbedPane.addTab("Approve Adoption", approveAdoptionPanel);
        tabbedPane.addTab("Adoption Report", reportPanel);

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 0) {
                peoplePanel.reloadData();
            } else if (idx == 1) {
                requestsPanel.reloadData();
            } else if (idx == 2) {
                approveAdoptionPanel.reloadData();
            } else if (idx == 3) {
                reportPanel.reloadData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    public void refreshAllTabs() {
        peoplePanel.reloadData();
        requestsPanel.reloadData();
        approveAdoptionPanel.reloadData();
        reportPanel.reloadData();
    }

}
