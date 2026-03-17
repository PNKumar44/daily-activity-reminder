package com.example.reminder;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class ActivityDialog extends JDialog {

    private JTextField nameField;
    private JSpinner timeSpinner;
    private JCheckBox enabledCheckBox;
    private JButton okButton;
    private JButton cancelButton;

    private Activity activity;

    public ActivityDialog(Frame parent, String title, Activity activityToEdit) {
        super(parent, title, true);
        this.activity = null; // Result

        setLayout(new BorderLayout());
        initComponents(activityToEdit);
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents(Activity activityToEdit) {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Activity Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Time (HH:mm):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        SpinnerDateModel spinnerModel = new SpinnerDateModel();
        timeSpinner = new JSpinner(spinnerModel);
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(timeSpinner, "HH:mm");
        timeSpinner.setEditor(timeEditor);
        formPanel.add(timeSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Enabled:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        enabledCheckBox = new JCheckBox();
        enabledCheckBox.setSelected(true);
        formPanel.add(enabledCheckBox, gbc);

        if (activityToEdit != null) {
            nameField.setText(activityToEdit.getName());
            Date date = Date.from(activityToEdit.getTime().atDate(java.time.LocalDate.now()).atZone(ZoneId.systemDefault()).toInstant());
            timeSpinner.setValue(date);
            enabledCheckBox.setSelected(activityToEdit.isEnabled());
        } else {
            timeSpinner.setValue(new Date()); // Default to current time
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        okButton = new JButton("OK");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        okButton.addActionListener(e -> onOK());
        cancelButton.addActionListener(e -> dispose());

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void onOK() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Activity name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Date date = (Date) timeSpinner.getValue();
        LocalTime time = date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
        this.activity = new Activity(name, time, enabledCheckBox.isSelected());
        dispose();
    }

    public Activity showDialog() {
        setVisible(true);
        return this.activity;
    }
}

