package com.kennel.stays.ui;

import com.kennel.common.Async;
import com.kennel.common.Dialogs;
import com.kennel.stays.model.Kennel;
import com.kennel.stays.service.KennelService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;

/** CRUD tab for kennels. */
public class KennelPanel extends JPanel implements Refreshable {

    private final KennelService service = new KennelService();
    private final Runnable onChange;
    private final KennelTableModel tableModel = new KennelTableModel();
    private final JTable table = new JTable(tableModel);

    private final JTextField capacityField = new JTextField(10);
    private final JTextField chargeField = new JTextField(10);
    private final JTextField detailsField = new JTextField(25);
    private Integer currentId; // null = creating a new kennel

    /** onChange runs after a change so the other tabs can refresh. */
    public KennelPanel(Runnable onChange) {
        super(new BorderLayout(8, 8));
        this.onChange = onChange;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });

        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Capacity", capacityField);
        UiUtil.addRow(form, 1, "Daily charge", chargeField);
        UiUtil.addRow(form, 2, "Other details", detailsField);

        JButton newButton = new JButton("New");
        JButton saveButton = new JButton("Save");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");
        newButton.addActionListener(e -> clearForm());
        saveButton.addActionListener(e -> save());
        deleteButton.addActionListener(e -> delete());
        refreshButton.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(newButton);
        buttons.add(saveButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    @Override
    public void refresh() {
        Async.run(service::listAll, tableModel::setRows, e -> Dialogs.error(this, e));
    }

    private void onRowSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        Kennel k = tableModel.getRow(table.convertRowIndexToModel(viewRow));
        currentId = k.kennelId();
        capacityField.setText(UiUtil.text(k.capacity()));
        chargeField.setText(UiUtil.text(k.dailyCharge()));
        detailsField.setText(UiUtil.text(k.otherDetails()));
    }

    private void save() {
        final Kennel kennel;
        try {
            kennel = new Kennel(currentId,
                    UiUtil.parseInt(capacityField.getText(), "Capacity"),
                    UiUtil.parseDecimal(chargeField.getText(), "Daily charge"),
                    UiUtil.blankToNull(detailsField.getText()));
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex);
            return;
        }
        Async.run(() -> {
            if (kennel.kennelId() == null) {
                service.create(kennel);
            } else {
                service.update(kennel);
            }
            return null;
        }, done -> {
            clearForm();
            onChange.run();
        }, e -> Dialogs.error(this, e));
    }

    private void delete() {
        if (currentId == null) {
            Dialogs.info(this, "Select a kennel from the list first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete this kennel?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        final int kennelId = currentId;
        Async.run(() -> {
            service.delete(kennelId);
            return null;
        }, done -> {
            clearForm();
            onChange.run();
        }, e -> Dialogs.error(this, e));
    }

    private void clearForm() {
        currentId = null;
        table.clearSelection();
        capacityField.setText("");
        chargeField.setText("");
        detailsField.setText("");
    }

    /** TableModel for kennels. */
    private static class KennelTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"ID", "Capacity", "Daily charge", "Other details"};
        private List<Kennel> rows = new ArrayList<>();

        void setRows(List<Kennel> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        Kennel getRow(int modelRow) {
            return rows.get(modelRow);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Kennel k = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> k.kennelId();
                case 1 -> k.capacity();
                case 2 -> k.dailyCharge();
                case 3 -> k.otherDetails();
                default -> null;
            };
        }
    }
}