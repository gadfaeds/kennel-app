package com.kennel.people.ui;

import com.kennel.people.model.AdoptionRequest;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ApproveAdoptionPanel extends JPanel {

    private final AdoptionService adoptionService;
    private final PersonService personService;
    private final Runnable onDataChangedCallback;

    private final JComboBox<Person> cmbReviewer = new JComboBox<>();
    private final JTextField txtReviewDate = new JTextField(10);
    private final DefaultTableModel tableModel;
    private final JTable pendingTable;
    private List<AdoptionRequest> pendingRequests = new ArrayList<>();

    public ApproveAdoptionPanel(AdoptionService adoptionService,
                                PersonService personService, Runnable onDataChangedCallback) {
        this.adoptionService = adoptionService;
        this.personService = personService;
        this.onDataChangedCallback = onDataChangedCallback;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtReviewDate.setText(LocalDate.now().toString());

        String[] cols = {"Request ID", "Dog ID", "Dog Name", "Applicant", "Request Date", "Status", "Comments"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        pendingTable = new JTable(tableModel);
        pendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(pendingTable), BorderLayout.CENTER);

        reloadData();
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Process 3: Approve Pending Adoption Request"));

        JButton btnApprove = new JButton("Approve Selected Adoption");
        JButton btnRefresh = new JButton("Refresh Pending List");

        btnApprove.addActionListener(e -> executeApproval());
        btnRefresh.addActionListener(e -> reloadData());

        panel.add(new JLabel("Reviewed By (Staff):"));
        panel.add(cmbReviewer);
        panel.add(new JLabel("Approval Date (YYYY-MM-DD):"));
        panel.add(txtReviewDate);
        panel.add(btnApprove);
        panel.add(btnRefresh);

        return panel;
    }

    public final void reloadData() {
        try {
            cmbReviewer.removeAllItems();

            List<Person> staff = personService.getPeopleByType("EMP");
            if (staff.isEmpty()) {
                staff = personService.getAllPeople();
            }
            for (Person p : staff) {
                cmbReviewer.addItem(p);
            }

            pendingRequests = adoptionService.getPendingRequests();
            tableModel.setRowCount(0);
            for (AdoptionRequest r : pendingRequests) {
                tableModel.addRow(new Object[]{
                    r.getRequestId(),
                    r.getDogId(),
                    r.getDogName(),
                    r.getApplicantName(),
                    r.getRequestDate(),
                    r.getRequestStatus(),
                    r.getComments() != null ? r.getComments() : ""
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error loading pending adoptions: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void executeApproval() {
        int selectedRow = pendingTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= pendingRequests.size()) {
            JOptionPane.showMessageDialog(this, "Please select a Pending request from the table.");
            return;
        }

        Person reviewer = (Person) cmbReviewer.getSelectedItem();
        if (reviewer == null) {
            JOptionPane.showMessageDialog(this, "Please select the staff member reviewing the request.");
            return;
        }

        LocalDate approvalDate;
        try {
            approvalDate = LocalDate.parse(txtReviewDate.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        AdoptionRequest selected = pendingRequests.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Approve request #" + selected.getRequestId() + " for dog '" + selected.getDogName() +
                        "' by " + selected.getApplicantName() + "?\n" +
                        "This will mark the dog as adopted and reject any other pending requests for this dog.",
                "Confirm Adoption Approval", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int autoRejectedCount = adoptionService.approveAdoption(
                    selected.getRequestId(), reviewer.getPersonId(), approvalDate);

            JOptionPane.showMessageDialog(this,
                    "Adoption approved successfully!\n" +
                            "Competing pending requests automatically rejected: " + autoRejectedCount,
                    "Process 3 Completed", JOptionPane.INFORMATION_MESSAGE);

            reloadData();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Transaction rolled back:\n" + ex.getMessage(),
                    "Approval Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
