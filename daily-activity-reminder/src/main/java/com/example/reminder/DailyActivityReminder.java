package com.example.reminder;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class DailyActivityReminder {

    private JFrame frame;
    private JTable activityTable;
    private ActivityTableModel tableModel;
    private List<Activity> activities;
    private ActivityStore activityStore;
    private TrayIcon trayIcon;
    private Timer reminderTimer;

    public static void main(String[] args) {
        // Set Look and Feel to system default for a more native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(DailyActivityReminder::new);
    }

    public DailyActivityReminder() {
        activityStore = new ActivityStore();
        activities = activityStore.loadActivities();
        createAndShowGUI();
        setupSystemTray();
        startReminderScheduler();
    }

    private void createAndShowGUI() {
        frame = new JFrame("Daily Activity Reminder");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                frame.setVisible(false); // Hide to tray instead of closing
            }
        });
        frame.setSize(600, 400);

        // Table
        tableModel = new ActivityTableModel(activities);
        activityTable = new JTable(tableModel);
        activityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(activityTable);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        addButton.addActionListener(e -> addActivity());
        editButton.addActionListener(e -> editActivity());
        deleteButton.addActionListener(e -> deleteActivity());

        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);
        frame.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void setupSystemTray() {
        if (!SystemTray.isSupported()) {
            System.out.println("SystemTray is not supported");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Fallback to exit on close
            return;
        }

        PopupMenu popup = new PopupMenu();
        Image image = Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icon.png"));
        if (image == null) { // Fallback icon
             image = new ImageIcon(new byte[0]).getImage();
        }

        trayIcon = new TrayIcon(image, "Daily Activity Reminder");
        trayIcon.setImageAutoSize(true);

        MenuItem showItem = new MenuItem("Show");
        showItem.addActionListener(e -> frame.setVisible(true));

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> {
            reminderTimer.cancel();
            SystemTray.getSystemTray().remove(trayIcon);
            System.exit(0);
        });

        popup.add(showItem);
        popup.addSeparator();
        popup.add(exitItem);

        trayIcon.setPopupMenu(popup);
        trayIcon.addActionListener(e -> frame.setVisible(true)); // Double-click to show

        try {
            SystemTray.getSystemTray().add(trayIcon);
        } catch (AWTException e) {
            System.out.println("TrayIcon could not be added.");
        }
    }

    private void startReminderScheduler() {
        reminderTimer = new Timer(true); // Run as a daemon thread
        reminderTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkForDueActivities();
            }
        }, 0, 60 * 1000); // Check every minute
    }

    private void checkForDueActivities() {
        LocalTime now = LocalTime.now().withSecond(0).withNano(0);
        for (Activity activity : activities) {
            if (activity.isEnabled() && activity.getTime().equals(now)) {
                showNotification(activity);
            }
        }
    }

    private void showNotification(Activity activity) {
        if (trayIcon != null) {
            trayIcon.displayMessage("Activity Reminder",
                    "It's time for: " + activity.getName(),
                    TrayIcon.MessageType.INFO);
        }
    }

    private void addActivity() {
        ActivityDialog dialog = new ActivityDialog(frame, "Add New Activity", null);
        Activity newActivity = dialog.showDialog();
        if (newActivity != null) {
            activities.add(newActivity);
            tableModel.fireTableDataChanged();
            saveActivities();
        }
    }

    private void editActivity() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow >= 0) {
            Activity activityToEdit = activities.get(activityTable.convertRowIndexToModel(selectedRow));
            ActivityDialog dialog = new ActivityDialog(frame, "Edit Activity", activityToEdit);
            Activity editedActivity = dialog.showDialog();
            if (editedActivity != null) {
                // Update the original object
                activityToEdit.setName(editedActivity.getName());
                activityToEdit.setTime(editedActivity.getTime());
                activityToEdit.setEnabled(editedActivity.isEnabled());
                tableModel.fireTableRowsUpdated(selectedRow, selectedRow);
                saveActivities();
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Please select an activity to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteActivity() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = activityTable.convertRowIndexToModel(selectedRow);
            int choice = JOptionPane.showConfirmDialog(frame,
                    "Are you sure you want to delete the activity: " + activities.get(modelRow).getName() + "?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                activities.remove(modelRow);
                tableModel.fireTableRowsDeleted(selectedRow, selectedRow);
                saveActivities();
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Please select an activity to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void saveActivities() {
        activityStore.saveActivities(activities);
    }
}

