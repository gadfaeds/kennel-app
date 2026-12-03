package com.kennel.people.ui;

import com.kennel.people.model.AdoptionReportRow;
import com.kennel.people.service.AdoptionService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class AdoptionReportPanel extends JPanel {
    private final AdoptionService adoptionService;

    private final JComboBox<String> cmbStatusFilter =
            new JComboBox<>(new String[]{"ALL", "Pending", "Approved", "Rejected", "Cancelled"});
    private final DefaultTableModel tableModel;
    private final JTable reportTable;

    public AdoptionReportPanel(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {
                "Request ID", "Dog Name", "Applicant Name",
                "Request Date", "Status", "Reviewed By", "Review Date"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reportTable = new JTable(tableModel);

        add(buildFilterBar(), BorderLayout.NORTH);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        reloadData();
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.setBorder(BorderFactory.createTitledBorder("Report 3: Adoption Requests by Status"));

        JButton btnFilter = new JButton("Filter / Refresh");
        JButton btnExportPdf = new JButton("Export PDF");

        cmbStatusFilter.addActionListener(e -> reloadData());
        btnFilter.addActionListener(e -> reloadData());
        btnExportPdf.addActionListener(e -> {
            String selectedStatus = (String) cmbStatusFilter.getSelectedItem();
            PdfReportExporter.exportTableToPdf(
                    this,
                    reportTable,
                    "Kennel Report 3 - Adoption Requests by Status",
                    "Status Filter: " + selectedStatus + " | Total Records: " + tableModel.getRowCount()
            );
        });

        bar.add(new JLabel("Request Status:"));
        bar.add(cmbStatusFilter);
        bar.add(btnFilter);
        bar.add(btnExportPdf);

        return bar;
    }

    public final void reloadData() {
        try {
            String status = (String) cmbStatusFilter.getSelectedItem();
            List<AdoptionReportRow> rows = adoptionService.getReportByStatus(status);
            tableModel.setRowCount(0);
            for (AdoptionReportRow r : rows) {
                tableModel.addRow(new Object[]{
                        r.getRequestId(),
                        r.getDogName(),
                        r.getApplicantName(),
                        r.getRequestDate(),
                        r.getStatus(),
                        r.getReviewerName(),
                        r.getReviewDate() != null ? r.getReviewDate() : "-"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error generating report: " + ex.getMessage(),
                    "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
