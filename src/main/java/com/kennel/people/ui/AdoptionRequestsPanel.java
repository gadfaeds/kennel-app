package com.kennel.people.ui;

import com.kennel.people.model.AdoptionRequest;
import com.kennel.people.model.DogOption;
import com.kennel.people.model.Person;
import com.kennel.people.service.AdoptionService;
import com.kennel.people.service.PersonService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdoptionRequestsPanel extends JPanel{
    private final AdoptionService adoptionService;
    private final PersonService personService;
    private final Runnable onDataChangedCallback;

    private final JTextField txtRequestId = new JTextField(6);
    private final JComboBox<DogOption> cmbDog = new JComboBox<>();
    private final JComboBox<Person> cmbApplicant = new JComboBox<>();
    private final JTextField txtRequestDate = new JTextField(10);
    private final JComboBox<String> cmbStatus =
            new JComboBox<>(new String[]{"Pending", "Approved", "Rejected", "Cancelled"});
    private final JComboBox<Person> cmbReviewer = new JComboBox<>();
    private final JTextField txtReviewDate = new JTextField(10);
    private final JTextField txtComments = new JTextField(25);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<AdoptionRequest> currentRequests = new ArrayList<>();

    public AdoptionRequestsPanel(AdoptionService adoptionService, PersonService personService, Runnable onDataChangedCallback) {
        this.adoptionService = adoptionService;
        this.personService = personService;
        this.onDataChangedCallback = onDataChangedCallback;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        String[] cols = {"ID", "Dog", "Applicant", "Request Date", "Status", "Reviewed By", "Review Date", "Comments"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        reloadData();
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(5, 5));
        wrapper.setBorder(BorderFactory.createTitledBorder("Adoption Request Details"));

        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridy = 0;
        gbc.gridx = 0; fields.add(new JLabel("Request ID:"), gbc);
        gbc.gridx = 1; fields.add(txtRequestId, gbc);
        gbc.gridx = 2; fields.add(new JLabel("Dog *:"), gbc);
        gbc.gridx = 3; fields.add(cmbDog, gbc);
        gbc.gridx = 4; fields.add(new JLabel("Applicant *:"), gbc);
        gbc.gridx = 5; fields.add(cmbApplicant, gbc);

        // Row 1
        gbc.gridy = 1;
        gbc.gridx = 0; fields.add(new JLabel("Request Date (YYYY-MM-DD) *:"), gbc);
        gbc.gridx = 1; fields.add(txtRequestDate, gbc);
        gbc.gridx = 2; fields.add(new JLabel("Status *:"), gbc);
        gbc.gridx = 3; fields.add(cmbStatus, gbc);
        gbc.gridx = 4; fields.add(new JLabel("Reviewed By:"), gbc);
        gbc.gridx = 5; fields.add(cmbReviewer, gbc);

        // Row 2
        gbc.gridy = 2;
        gbc.gridx = 0; fields.add(new JLabel("Review Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; fields.add(txtReviewDate, gbc);
        gbc.gridx = 2; fields.add(new JLabel("Comments:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 3; fields.add(txtComments, gbc);
        gbc.gridwidth = 1;

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClear = new JButton("Clear / New");
        JButton btnCreate = new JButton("Create");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        btnClear.addActionListener(e -> clearForm());
        btnCreate.addActionListener(e -> saveRequest(true));
        btnUpdate.addActionListener(e -> saveRequest(false));
        btnDelete.addActionListener(e -> deleteSelectedRequest());
        btnRefresh.addActionListener(e -> reloadData());

        buttons.add(btnClear);
        buttons.add(btnCreate);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnRefresh);

        wrapper.add(fields, BorderLayout.CENTER);
        wrapper.add(buttons, BorderLayout.SOUTH);
        return wrapper;
    }

    public final void reloadData() {
        try {
            cmbDog.removeAllItems();
            for (DogOption dog : adoptionService.getAllDogsForSelection()) {
                cmbDog.addItem(dog);
            }

            List<Person> people = personService.getAllPeople();
            cmbApplicant.removeAllItems();
            cmbReviewer.removeAllItems();
            cmbReviewer.addItem(null);
            for (Person p : people) {
                cmbApplicant.addItem(p);
                cmbReviewer.addItem(p);
            }

            currentRequests = adoptionService.getAllRequests();
            tableModel.setRowCount(0);
            for (AdoptionRequest r : currentRequests) {
                tableModel.addRow(new Object[]{
                        r.getRequestId(),
                        r.getDogName(),
                        r.getApplicantName(),
                        r.getRequestDate(),
                        r.getRequestStatus(),
                        r.getReviewerName() != null ? r.getReviewerName() : "-",
                        r.getReviewDate() != null ? r.getReviewDate() : "-",
                        r.getComments() != null ? r.getComments() : ""
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading adoption requests: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveRequest(boolean isCreate) {
        try {
            AdoptionRequest req = buildRequestFromForm();
            if (isCreate) {
                req.setRequestId(null);
                adoptionService.createRequest(req);
                JOptionPane.showMessageDialog(this, "Adoption request created (ID: " + req.getRequestId() + ").");
            } else {
                if (txtRequestId.getText().isBlank()) {
                    JOptionPane.showMessageDialog(this, "Select a request from the table to update.");
                    return;
                }
                req.setRequestId(Integer.parseInt(txtRequestId.getText()));
                adoptionService.updateRequest(req);
                JOptionPane.showMessageDialog(this, "Adoption request updated.");
            }
            clearForm();
            reloadData();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation / Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedRequest() {
        if (txtRequestId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a request from the table to delete.");
            return;
        }
        int id = Integer.parseInt(txtRequestId.getText());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete adoption request #" + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            adoptionService.deleteRequest(id);
            clearForm();
            reloadData();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this, "Adoption request deleted.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private AdoptionRequest buildRequestFromForm() {
        AdoptionRequest r = new AdoptionRequest();
        DogOption dog = (DogOption) cmbDog.getSelectedItem();
        Person applicant = (Person) cmbApplicant.getSelectedItem();
        Person reviewer = (Person) cmbReviewer.getSelectedItem();

        if (dog == null || applicant == null) {
            throw new IllegalArgumentException("Dog and Applicant are required.");
        }

        r.setDogId(dog.getDogId());
        r.setPersonId(applicant.getPersonId());
        r.setRequestDate(LocalDate.parse(txtRequestDate.getText().trim()));
        r.setRequestStatus((String) cmbStatus.getSelectedItem());
        r.setReviewedBy(reviewer != null ? reviewer.getPersonId() : null);

        String revDateStr = txtReviewDate.getText().trim();
        r.setReviewDate(revDateStr.isEmpty() ? null : LocalDate.parse(revDateStr));
        r.setComments(txtComments.getText().trim());
        return r;
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRequests.size()) {
            return;
        }
        AdoptionRequest r = currentRequests.get(row);
        txtRequestId.setText(String.valueOf(r.getRequestId()));
        selectDogById(r.getDogId());
        selectPersonById(cmbApplicant, r.getPersonId());
        txtRequestDate.setText(r.getRequestDate() != null ? r.getRequestDate().toString() : "");
        cmbStatus.setSelectedItem(r.getRequestStatus());
        if (r.getReviewedBy() != null) {
            selectPersonById(cmbReviewer, r.getReviewedBy());
        } else {
            cmbReviewer.setSelectedIndex(0);
        }
        txtReviewDate.setText(r.getReviewDate() != null ? r.getReviewDate().toString() : "");
        txtComments.setText(r.getComments() != null ? r.getComments() : "");
    }

    private void selectDogById(int dogId) {
        for (int i = 0; i < cmbDog.getItemCount(); i++) {
            if (cmbDog.getItemAt(i).getDogId() == dogId) {
                cmbDog.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectPersonById(JComboBox<Person> combo, int personId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Person p = combo.getItemAt(i);
            if (p != null && p.getPersonId() == personId) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        table.clearSelection();
        txtRequestId.setText("");
        txtRequestDate.setText(LocalDate.now().toString());
        cmbStatus.setSelectedItem("Pending");
        cmbReviewer.setSelectedIndex(0);
        txtReviewDate.setText("");
        txtComments.setText("");
    }
}
