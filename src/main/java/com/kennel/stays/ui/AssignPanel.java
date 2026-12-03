package com.kennel.stays.ui;

import com.kennel.common.Async;
import com.kennel.common.Dialogs;
import com.kennel.stays.model.DogOption;
import com.kennel.stays.model.KennelOption;
import com.kennel.stays.model.Stay;
import com.kennel.stays.service.StayService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.time.LocalDate;

/** Process 1 tab: assign a dog to a kennel. */
public class AssignPanel extends JPanel implements Refreshable {

    private final StayService service = new StayService();
    private final Runnable onChange;

    private final JComboBox<DogOption> dogCombo = new JComboBox<>();
    private final JComboBox<KennelOption> kennelCombo = new JComboBox<>();
    private final JTextField fromField = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField toField = new JTextField(12);
    private final JTextField commentsField = new JTextField(25);

    /** onChange runs after a successful assignment so the other tabs can refresh. */
    public AssignPanel(Runnable onChange) {
        super(new BorderLayout(8, 8));
        this.onChange = onChange;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        UiUtil.addRow(form, 0, "Dog", dogCombo);
        UiUtil.addRow(form, 1, "Kennel", kennelCombo);
        UiUtil.addRow(form, 2, "From (yyyy-MM-dd)", fromField);
        UiUtil.addRow(form, 3, "To (yyyy-MM-dd, optional)", toField);
        UiUtil.addRow(form, 4, "Comments", commentsField);

        JButton assignButton = new JButton("Assign dog to kennel");
        assignButton.addActionListener(e -> assign());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(assignButton);

        JLabel hint = new JLabel("Leave \"To\" empty for an open stay (the amount due is calculated when it ends).");

        JPanel north = new JPanel(new BorderLayout(0, 6));
        north.add(hint, BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        refresh();
    }

    @Override
    public void refresh() {
        Async.run(service::loadOptions, options -> {
            int dogIndex = dogCombo.getSelectedIndex();
            int kennelIndex = kennelCombo.getSelectedIndex();
            dogCombo.removeAllItems();
            kennelCombo.removeAllItems();
            options.dogs().forEach(dogCombo::addItem);
            options.kennels().forEach(kennelCombo::addItem);
            if (dogIndex >= 0 && dogIndex < dogCombo.getItemCount()) {
                dogCombo.setSelectedIndex(dogIndex);
            }
            if (kennelIndex >= 0 && kennelIndex < kennelCombo.getItemCount()) {
                kennelCombo.setSelectedIndex(kennelIndex);
            }
        }, e -> Dialogs.error(this, e));
    }

    private void assign() {
        DogOption dog = (DogOption) dogCombo.getSelectedItem();
        KennelOption kennel = (KennelOption) kennelCombo.getSelectedItem();
        final LocalDate from;
        final LocalDate to;
        try {
            if (dog == null || kennel == null) {
                throw new IllegalArgumentException("Select a dog and a kennel.");
            }
            from = UiUtil.parseDate(fromField.getText(), "From");
            to = UiUtil.parseDate(toField.getText(), "To");
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex);
            return;
        }
        String comments = commentsField.getText();

        Async.run(() -> service.assign(dog.dogId(), kennel.kennelId(), from, to, comments), stay -> {
            Dialogs.info(this, "Dog assigned." + amountText(stay));
            toField.setText("");
            commentsField.setText("");
            onChange.run();
        }, e -> Dialogs.error(this, e));
    }

    private static String amountText(Stay stay) {
        return stay.amountDue() == null
                ? " The amount due will be calculated when the stay gets an end date."
                : " Amount due: " + stay.amountDue();
    }
}