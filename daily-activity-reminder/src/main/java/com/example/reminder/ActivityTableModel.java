package com.example.reminder;

import javax.swing.table.AbstractTableModel;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ActivityTableModel extends AbstractTableModel {

    private final List<Activity> activities;
    private final String[] columnNames = {"Activity Name", "Time", "Enabled"};
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public ActivityTableModel(List<Activity> activities) {
        this.activities = activities;
    }

    @Override
    public int getRowCount() {
        return activities.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 2) {
            return Boolean.class;
        }
        return String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == 2; // Only "Enabled" checkbox is directly editable
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Activity activity = activities.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return activity.getName();
            case 1:
                return activity.getTime().format(timeFormatter);
            case 2:
                return activity.isEnabled();
            default:
                return null;
        }
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex == 2 && aValue instanceof Boolean) {
            activities.get(rowIndex).setEnabled((Boolean) aValue);
            fireTableCellUpdated(rowIndex, columnIndex);
        }
    }
}

