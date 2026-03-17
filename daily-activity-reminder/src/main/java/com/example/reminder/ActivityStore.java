package com.example.reminder;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ActivityStore {
    private static final String STORE_FILE = "activities.csv";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public List<Activity> loadActivities() {
        List<Activity> activities = new ArrayList<>();
        File file = new File(STORE_FILE);
        if (!file.exists()) {
            return activities;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length == 3) {
                    String name = parts[0];
                    LocalTime time = LocalTime.parse(parts[1], TIME_FORMATTER);
                    boolean enabled = Boolean.parseBoolean(parts[2]);
                    activities.add(new Activity(name, time, enabled));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading activities: " + e.getMessage());
            // In a real app, show a dialog to the user
        }
        return activities;
    }

    public void saveActivities(List<Activity> activities) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STORE_FILE))) {
            for (Activity activity : activities) {
                String line = String.join(",",
                        activity.getName(),
                        activity.getTime().format(TIME_FORMATTER),
                        String.valueOf(activity.isEnabled())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving activities: " + e.getMessage());
            // In a real app, show a dialog to the user
        }
    }
}

