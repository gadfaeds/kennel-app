package com.kennel.stays.ui;

import com.kennel.common.Async;
import com.kennel.common.Dialogs;
import com.kennel.stays.model.StayKey;
import com.kennel.stays.model.StayRow;
import com.kennel.stays.service.StayService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.time.LocalDate;

/** CRUD tab for stays. New stays are created in the Assign tab; here you list, end/edit and delete them. */
public class StayCrudPanel extends JPanel implements Refreshable {

    private final StayService service = new StayService();
    private final Runnable onChange;
    private final StayRowTableModel tableModel = new StayRowTableModel();
    private final JTable table = new JTable(tableModel);

    private final JLabel keyLabel = new JLabel("(select a stay)");
    private final JTextField toField = new JTextField(12);
    private final JTextField commentsField = new JTextField(25);
    private StayKey currentKey; // null = nothing selected

    /** onChange runs after a change so the other tabs can refresh. */
    public StayCrudPanel(Runnable onChange) {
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
        UiUtil.addRow(form, 0, "Stay (dog / kennel / from)", keyLabel);
        UiUtil.addRow(form, 1, "To (yyyy-MM-dd, empty = open)", toField);
        UiUtil.addRow(form, 2, "Comments", commentsField);

        JButton saveButton = new JButton("Save changes");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");
        saveButton.addActionListener(e -> save());
        deleteButton.addActionListener(e -> delete());
        refreshButton.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(saveButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(new JLabel("New stays: use the Assign tab."));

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
        StayRow r = tableModel.getRow(table.convertRowIndexToModel(viewRow));
        currentKey = r.key();
        keyLabel.setText(r.dogName() + " (#" + r.dogId() + ") / kennel " + r.kennelId() + " / " + r.dateFrom());
        toField.setText(UiUtil.text(r.dateTo()));
        commentsField.setText(UiUtil.text(r.comments()));
    }

    private void save() {
        if (currentKey == null) {
            Dialogs.info(this, "Select a stay from the list first.");
            return;
        }
        final LocalDate dateTo;
        try {
            dateTo = UiUtil.parseDate(toField.getText(), "To");
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex);
            return;
        }
        final StayKey key = currentKey;
        String comments = commentsField.getText();
        Async.run(() -> {
            service.updateStay(key, dateTo, comments);
            return null;
        }, done -> {
            clearForm();
            onChange.run();
        }, e -> Dialogs.error(this, e));
    }

    private void delete() {
        if (currentKey == null) {
            Dialogs.info(this, "Select a stay from the list first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete this stay?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        final StayKey key = currentKey;
        Async.run(() -> {
            service.delete(key);
            return null;
        }, done -> {
            clearForm();
            onChange.run();
        }, e -> Dialogs.error(this, e));
    }

    private void clearForm() {
        currentKey = null;
        table.clearSelection();
        keyLabel.setText("(select a stay)");
        toField.setText("");
        commentsField.setText("");
    }
}
