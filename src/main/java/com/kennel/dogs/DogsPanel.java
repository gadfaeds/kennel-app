package com.kennel.dogs;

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
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * CRUD screen for dogs: a table on top, a form in the middle and buttons at the bottom.
 * Click a row to load it into the form, then press Update or Delete.
 */
public class DogsPanel extends JPanel {

    private static final String[] COLUMNS =
            {"ID", "Name", "Breed", "Size", "Abandoned", "Age", "Weight (kg)", "Arrived", "Adopted"};

    private final DogService service = new DogService();

    // Form components
    private final JTextField nameField = new JTextField();
    private final JComboBox<DogDAO.Option> breedCombo = new JComboBox<>();
    private final JComboBox<DogDAO.Option> sizeCombo = new JComboBox<>();
    private final JComboBox<DogDAO.Option> ownerCombo = new JComboBox<>();
    private final JComboBox<String> abandonedCombo = new JComboBox<>(new String[]{"N", "Y"});
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female"});
    private final JTextField ageField = new JTextField();
    private final JTextField weightField = new JTextField();
    private final JTextField birthField = new JTextField();
    private final JTextField arrivedField = new JTextField();
    private final JTextField adoptedField = new JTextField();
    private final JTextField departedField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField detailsField = new JTextField();

    // Table
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the table is read only, editing is done in the form
        }
    };
    private final JTable table = new JTable(tableModel);

    /** Dogs currently shown. Row i of the table = dogs.get(i). */
    private List<Dog> dogs = new ArrayList<>();

    public DogsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildButtonsPanel(), BorderLayout.SOUTH);

        loadCombos();
        refreshTable();
    }

    // ------------------------------------------------------------ BUILD UI

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        addRow(form, "Name *", nameField);
        addRow(form, "Breed *", breedCombo);
        addRow(form, "Size *", sizeCombo);
        addRow(form, "Owner / contact", ownerCombo);
        addRow(form, "Abandoned (Y/N) *", abandonedCombo);
        addRow(form, "Gender", genderCombo);
        addRow(form, "Age (years)", ageField);
        addRow(form, "Weight (kg)", weightField);
        addRow(form, "Birth date (yyyy-MM-dd)", birthField);
        addRow(form, "Arrived (yyyy-MM-dd)", arrivedField);
        addRow(form, "Adopted (yyyy-MM-dd)", adoptedField);
        addRow(form, "Departed (yyyy-MM-dd)", departedField);
        addRow(form, "Selling price", priceField);
        addRow(form, "Other details", detailsField);
        form.setBorder(BorderFactory.createTitledBorder("Dog data"));
        return form;
    }

    private void addRow(JPanel form, String label, Component field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(false);
        // When the user clicks a row, load that dog into the form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });
        return new JScrollPane(table);
    }

    private JPanel buildButtonsPanel() {
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        addButton.addActionListener(e -> onAdd());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        return buttons;
    }

    // ------------------------------------------------------------- ACTIONS

    private void onAdd() {
        try {
            Dog dog = readForm();
            service.add(dog);
            refreshTable();
            clearForm();
            showInfo("Dog added.");
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void onUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Select a dog from the table first.");
            return;
        }
        try {
            Dog dog = readForm();
            dog.setDogId(dogs.get(row).getDogId());
            service.update(dog);
            refreshTable();
            showInfo("Dog updated.");
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showWarning("Select a dog from the table first.");
            return;
        }
        Dog selected = dogs.get(row);
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete dog \"" + selected.getName() + "\"?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.delete(selected.getDogId());
            refreshTable();
            clearForm();
            showInfo("Dog deleted.");
        } catch (SQLException e) {
            // 23503 = foreign key violation (the dog has stays, treatments, requests...)
            if ("23503".equals(e.getSQLState())) {
                showWarning("This dog cannot be deleted because it has related records "
                        + "(stays, treatments or adoption requests).");
            } else {
                showError(e);
            }
        }
    }

    // ---------------------------------------------------------- DATA TO UI

    private void loadCombos() {
        try {
            breedCombo.removeAllItems();
            for (DogDAO.Option option : service.breeds()) {
                breedCombo.addItem(option);
            }
            sizeCombo.removeAllItems();
            for (DogDAO.Option option : service.sizes()) {
                sizeCombo.addItem(option);
            }
            ownerCombo.removeAllItems();
            ownerCombo.addItem(new DogDAO.Option(null, "(none)"));
            for (DogDAO.Option option : service.people()) {
                ownerCombo.addItem(option);
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void refreshTable() {
        try {
            dogs = service.list();
            tableModel.setRowCount(0);
            for (Dog d : dogs) {
                tableModel.addRow(new Object[]{
                        d.getDogId(), d.getName(), d.getBreedName(), d.getSizeName(),
                        d.getAbandonedYn(), d.getAge(), d.getWeight(),
                        d.getDateArrived(), d.getDateAdopted()});
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= dogs.size()) {
            return;
        }
        Dog d = dogs.get(row);
        nameField.setText(d.getName());
        selectOption(breedCombo, d.getBreedCode());
        selectOption(sizeCombo, d.getSizeCode());
        selectOption(ownerCombo, d.getPersonId() == null ? null : String.valueOf(d.getPersonId()));
        abandonedCombo.setSelectedItem(d.getAbandonedYn());
        genderCombo.setSelectedItem(d.getGender());
        ageField.setText(text(d.getAge()));
        weightField.setText(text(d.getWeight()));
        birthField.setText(text(d.getDateOfBirth()));
        arrivedField.setText(text(d.getDateArrived()));
        adoptedField.setText(text(d.getDateAdopted()));
        departedField.setText(text(d.getDateDeparted()));
        priceField.setText(text(d.getSellingPrice()));
        detailsField.setText(text(d.getOtherDetails()));
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        if (breedCombo.getItemCount() > 0) breedCombo.setSelectedIndex(0);
        if (sizeCombo.getItemCount() > 0) sizeCombo.setSelectedIndex(0);
        if (ownerCombo.getItemCount() > 0) ownerCombo.setSelectedIndex(0);
        abandonedCombo.setSelectedIndex(0);
        genderCombo.setSelectedIndex(0);
        ageField.setText("");
        weightField.setText("");
        birthField.setText("");
        arrivedField.setText("");
        adoptedField.setText("");
        departedField.setText("");
        priceField.setText("");
        detailsField.setText("");
    }

    // ---------------------------------------------------------- UI TO DATA

    /** Builds a Dog from the form. Throws IllegalArgumentException if a number or date is badly written. */
    private Dog readForm() {
        Dog dog = new Dog();
        dog.setName(nameField.getText().trim());

        DogDAO.Option breed = (DogDAO.Option) breedCombo.getSelectedItem();
        dog.setBreedCode(breed == null ? null : breed.code());

        DogDAO.Option size = (DogDAO.Option) sizeCombo.getSelectedItem();
        dog.setSizeCode(size == null ? null : size.code());

        DogDAO.Option owner = (DogDAO.Option) ownerCombo.getSelectedItem();
        dog.setPersonId(owner == null || owner.code() == null ? null : Integer.valueOf(owner.code()));

        dog.setAbandonedYn((String) abandonedCombo.getSelectedItem());
        dog.setGender((String) genderCombo.getSelectedItem());
        dog.setAge(parseInteger(ageField.getText(), "Age"));
        dog.setWeight(parseDecimal(weightField.getText(), "Weight"));
        dog.setDateOfBirth(parseDate(birthField.getText(), "Birth date"));
        dog.setDateArrived(parseDate(arrivedField.getText(), "Arrived"));
        dog.setDateAdopted(parseDate(adoptedField.getText(), "Adopted"));
        dog.setDateDeparted(parseDate(departedField.getText(), "Departed"));
        dog.setSellingPrice(parseDecimal(priceField.getText(), "Selling price"));
        dog.setOtherDetails(detailsField.getText().trim());
        return dog;
    }

    private Integer parseInteger(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    private BigDecimal parseDecimal(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number (example: 12.5).");
        }
    }

    private LocalDate parseDate(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());   // format yyyy-MM-dd
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must use the format yyyy-MM-dd (example: 2026-11-30).");
        }
    }

    // ------------------------------------------------------------- HELPERS

    /** Selects the combo item whose code matches. If code is null, selects the item with a null code. */
    private void selectOption(JComboBox<DogDAO.Option> combo, String code) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (Objects.equals(combo.getItemAt(i).code(), code)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Dogs", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
