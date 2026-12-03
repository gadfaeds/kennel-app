package com.kennel.people.ui;

import com.kennel.people.model.Person;
import com.kennel.people.model.PersonType;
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
import java.util.ArrayList;
import java.util.List;

public class PeoplePanel extends JPanel {
    private final PersonService personService;
    private final Runnable onDataChangedCallback;

    private final JTextField txtId = new JTextField(6);
    private final JComboBox<PersonType> cmbPersonType = new JComboBox<>();
    private final JTextField txtFirstName = new JTextField(15);
    private final JTextField txtLastName = new JTextField(15);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtHomePhone = new JTextField(12);
    private final JTextField txtCellNumber = new JTextField(12);
    private final JTextField txtStreet = new JTextField(18);
    private final JTextField txtCity = new JTextField(12);
    private final JTextField txtState = new JTextField(12);
    private final JTextField txtZipCode = new JTextField(8);
    private final JTextField txtOtherDetails = new JTextField(25);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Person> currentPeople = new ArrayList<>();

    public PeoplePanel(PersonService personService, Runnable onDataChangedCallback) {
        this.personService = personService;
        this.onDataChangedCallback = onDataChangedCallback;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtId.setEditable(false);

        String[] columns = {"ID", "Type", "First Name", "Last Name", "Email", "Cell Phone", "City", "State"};
        tableModel = new DefaultTableModel(columns, 0) {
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
        wrapper.setBorder(BorderFactory.createTitledBorder("Person Details"));

        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridy = 0;
        gbc.gridx = 0;
        fields.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        fields.add(txtId, gbc);
        gbc.gridx = 2;
        fields.add(new JLabel("Type *:"), gbc);
        gbc.gridx = 3;
        fields.add(cmbPersonType, gbc);
        gbc.gridx = 4;
        fields.add(new JLabel("Email (Unique):"), gbc);
        gbc.gridx = 5;
        fields.add(txtEmail, gbc);

        // Row 1
        gbc.gridy = 1;
        gbc.gridx = 0;
        fields.add(new JLabel("First Name *:"), gbc);
        gbc.gridx = 1;
        fields.add(txtFirstName, gbc);
        gbc.gridx = 2;
        fields.add(new JLabel("Last Name *:"), gbc);
        gbc.gridx = 3;
        fields.add(txtLastName, gbc);
        gbc.gridx = 4;
        fields.add(new JLabel("Cell Phone:"), gbc);
        gbc.gridx = 5;
        fields.add(txtCellNumber, gbc);

        // Row 2
        gbc.gridy = 2;
        gbc.gridx = 0;
        fields.add(new JLabel("Home Phone:"), gbc);
        gbc.gridx = 1;
        fields.add(txtHomePhone, gbc);
        gbc.gridx = 2;
        fields.add(new JLabel("Street:"), gbc);
        gbc.gridx = 3;
        fields.add(txtStreet, gbc);
        gbc.gridx = 4;
        fields.add(new JLabel("City:"), gbc);
        gbc.gridx = 5;
        fields.add(txtCity, gbc);

        // Row 3
        gbc.gridy = 3;
        gbc.gridx = 0;
        fields.add(new JLabel("State:"), gbc);
        gbc.gridx = 1;
        fields.add(txtState, gbc);
        gbc.gridx = 2;
        fields.add(new JLabel("Zip Code:"), gbc);
        gbc.gridx = 3;
        fields.add(txtZipCode, gbc);
        gbc.gridx = 4;
        fields.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 5;
        fields.add(txtOtherDetails, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNew = new JButton("Clear / New");
        JButton btnSave = new JButton("Create");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        btnNew.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> savePerson(true));
        btnUpdate.addActionListener(e -> savePerson(false));
        btnDelete.addActionListener(e -> deleteSelectedPerson());
        btnRefresh.addActionListener(e -> reloadData());

        buttons.add(btnNew);
        buttons.add(btnSave);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnRefresh);

        wrapper.add(fields, BorderLayout.CENTER);
        wrapper.add(buttons, BorderLayout.SOUTH);
        return wrapper;
    }

    public final void reloadData() {
        try {
            PersonType selectedType = (PersonType) cmbPersonType.getSelectedItem();
            cmbPersonType.removeAllItems();
            for (PersonType type : personService.getAllPersonTypes()) {
                cmbPersonType.addItem(type);
            }
            if (selectedType != null) {
                selectTypeByCode(selectedType.getCode());
            }

            currentPeople = personService.getAllPeople();
            tableModel.setRowCount(0);
            for (Person p : currentPeople) {
                tableModel.addRow(new Object[]{
                        p.getPersonId(),
                        p.getPeopleTypeCode() + " - " + p.getPeopleTypeDescription(),
                        p.getFirstName(),
                        p.getLastName(),
                        p.getEmailAddress(),
                        p.getCellNumber(),
                        p.getCity(),
                        p.getState()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading people: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void savePerson(boolean isCreate) {
        try {
            Person p = buildPersonFromForm();
            if (isCreate) {
                p.setPersonId(null);
                personService.createPerson(p);
                JOptionPane.showMessageDialog(this, "Person created successfully (ID: " + p.getPersonId() + ").");
            } else {
                if (txtId.getText().isBlank()) {
                    JOptionPane.showMessageDialog(this, "Select a person from the table to update.");
                    return;
                }
                p.setPersonId(Integer.parseInt(txtId.getText()));
                personService.updatePerson(p);
                JOptionPane.showMessageDialog(this, "Person updated successfully.");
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

    private void deleteSelectedPerson() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a person from the table to delete.");
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete person ID " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            personService.deletePerson(id);
            clearForm();
            reloadData();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this, "Person deleted successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Person buildPersonFromForm() {
        Person p = new Person();
        PersonType type = (PersonType) cmbPersonType.getSelectedItem();
        p.setPeopleTypeCode(type != null ? type.getCode() : null);
        p.setFirstName(txtFirstName.getText().trim());
        p.setLastName(txtLastName.getText().trim());
        p.setEmailAddress(txtEmail.getText().trim());
        p.setHomePhone(txtHomePhone.getText().trim());
        p.setCellNumber(txtCellNumber.getText().trim());
        p.setStreet(txtStreet.getText().trim());
        p.setCity(txtCity.getText().trim());
        p.setState(txtState.getText().trim());
        p.setZipCode(txtZipCode.getText().trim());
        p.setOtherDetails(txtOtherDetails.getText().trim());
        return p;
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentPeople.size()) {
            return;
        }
        Person p = currentPeople.get(row);
        txtId.setText(String.valueOf(p.getPersonId()));
        selectTypeByCode(p.getPeopleTypeCode());
        txtFirstName.setText(nullToEmpty(p.getFirstName()));
        txtLastName.setText(nullToEmpty(p.getLastName()));
        txtEmail.setText(nullToEmpty(p.getEmailAddress()));
        txtHomePhone.setText(nullToEmpty(p.getHomePhone()));
        txtCellNumber.setText(nullToEmpty(p.getCellNumber()));
        txtStreet.setText(nullToEmpty(p.getStreet()));
        txtCity.setText(nullToEmpty(p.getCity()));
        txtState.setText(nullToEmpty(p.getState()));
        txtZipCode.setText(nullToEmpty(p.getZipCode()));
        txtOtherDetails.setText(nullToEmpty(p.getOtherDetails()));
    }

    private void selectTypeByCode(String code) {
        for (int i = 0; i < cmbPersonType.getItemCount(); i++) {
            PersonType item = cmbPersonType.getItemAt(i);

            if (item.getCode().equals(code)) {
                cmbPersonType.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        table.clearSelection();
        txtId.setText("");
        if (cmbPersonType.getItemCount() > 0) {
            cmbPersonType.setSelectedIndex(0);
        }
        txtFirstName.setText("");
        txtLastName.setText("");
        txtEmail.setText("");
        txtHomePhone.setText("");
        txtCellNumber.setText("");
        txtStreet.setText("");
        txtCity.setText("");
        txtState.setText("");
        txtZipCode.setText("");
        txtOtherDetails.setText("");
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
