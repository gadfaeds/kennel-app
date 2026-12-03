package com.kennel.stays.ui;

import com.kennel.common.Async;
import com.kennel.common.Dialogs;
import com.kennel.stays.service.PaymentService;
import com.kennel.stays.service.StayService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Process 2 tab: pick a stay with a pending balance and register a payment. */
public class PaymentPanel extends JPanel implements Refreshable {

    private final StayService stayService = new StayService();
    private final PaymentService paymentService = new PaymentService();
    private final Runnable onChange;

    private final StayRowTableModel tableModel = new StayRowTableModel();
    private final JTable table = new JTable(tableModel);

    private final JTextField amountField = new JTextField(12);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 12);
    private final JComboBox<String> methodCombo = new JComboBox<>(new String[] {"Cash", "Card", "Transfer"});
    private final JTextField referenceField = new JTextField(20);
    private final JTextField commentsField = new JTextField(25);

    /** onChange runs after a successful payment so the other tabs can refresh. */
    public PaymentPanel(Runnable onChange) {
        super(new BorderLayout(8, 8));
        this.onChange = onChange;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Amount", amountField);
        UiUtil.addRow(form, 1, "Payment date (yyyy-MM-dd)", dateField);
        UiUtil.addRow(form, 2, "Method", methodCombo);
        UiUtil.addRow(form, 3, "Reference", referenceField);
        UiUtil.addRow(form, 4, "Comments", commentsField);

        JButton registerButton = new JButton("Register payment");
        JButton refreshButton = new JButton("Refresh");
        registerButton.addActionListener(e -> register());
        refreshButton.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(registerButton);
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
        Async.run(stayService::listPending, tableModel::setRows, e -> Dialogs.error(this, e));
    }

    private void register() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            Dialogs.info(this, "Select a stay from the list first.");
            return;
        }
        var key = tableModel.getRow(table.convertRowIndexToModel(viewRow)).key();
        final BigDecimal amount;
        final LocalDate date;
        try {
            amount = UiUtil.parseDecimal(amountField.getText(), "Amount");
            date = UiUtil.parseDate(dateField.getText(), "Payment date");
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex);
            return;
        }
        String method = (String) methodCombo.getSelectedItem();
        String reference = referenceField.getText();
        String comments = commentsField.getText();

        Async.run(() -> paymentService.register(key, date, amount, method, reference, comments), result -> {
            Dialogs.info(this, "Payment registered. Remaining balance: " + result.remaining());
            amountField.setText("");
            referenceField.setText("");
            commentsField.setText("");
            onChange.run();
        }, e -> Dialogs.error(this, e));
    }
}