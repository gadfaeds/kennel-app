package com.kennel.stays.ui;

import com.kennel.common.Async;
import com.kennel.common.Dialogs;
import com.kennel.common.PdfExporter;
import com.kennel.stays.model.StayRow;
import com.kennel.stays.service.StayService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;

/** Report 2 tab: stays with a pending balance, with PDF export. */
public class StayReportPanel extends JPanel implements Refreshable {

    private static final String TITLE = "Pending payments";

    private final StayService service = new StayService();
    private final StayRowTableModel tableModel = new StayRowTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel totalLabel = new JLabel("Total pending: 0.00");

    public StayReportPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        table.setAutoCreateRowSorter(true);

        JButton refreshButton = new JButton("Refresh");
        JButton exportButton = new JButton("Export PDF");
        refreshButton.addActionListener(e -> refresh());
        exportButton.addActionListener(e -> exportPdf());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel(TITLE));
        top.add(refreshButton);
        top.add(exportButton);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(totalLabel);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    @Override
    public void refresh() {
        Async.run(service::listPending, rows -> {
            tableModel.setRows(rows);
            BigDecimal total = rows.stream().map(StayRow::balance)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            totalLabel.setText("Total pending: " + total);
        }, e -> Dialogs.error(this, e));
    }

    private void exportPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("pending-payments.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        try {
            PdfExporter.export(TITLE, tableModel, file);
            Dialogs.info(this, "PDF saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            Dialogs.error(this, e);
        }
    }
}
