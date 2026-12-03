package com.kennel.stays.ui;

import com.kennel.stays.model.StayRow;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** TableModel for stays (stays tab, payments tab and pending-payments report). */
public class StayRowTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {
            "Dog ID", "Dog", "Kennel", "From", "To", "Amount due", "Paid", "Balance", "Comments"
    };

    private List<StayRow> rows = new ArrayList<>();

    public void setRows(List<StayRow> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public StayRow getRow(int modelRow) {
        return rows.get(modelRow);
    }

    public List<StayRow> getRows() {
        return rows;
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
        StayRow r = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> r.dogId();
            case 1 -> r.dogName();
            case 2 -> r.kennelId();
            case 3 -> r.dateFrom();
            case 4 -> r.dateTo();
            case 5 -> r.amountDue();
            case 6 -> r.paid();
            case 7 -> r.balance();
            case 8 -> r.comments();
            default -> null;
        };
    }
}