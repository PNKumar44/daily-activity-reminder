package com.example.reminder;

import java.time.LocalTime;
import java.util.Objects;

public class Activity {
    private String name;
    private LocalTime time;
    private boolean enabled;

    public Activity(String name, LocalTime time, boolean enabled) {
        this.name = name;
        this.time = time;
        this.enabled = enabled;
    }

    public String getName() {
        return name;
    }

    public LocalTime getTime() {
        return time;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}

