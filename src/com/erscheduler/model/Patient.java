package com.erscheduler.model;

import java.awt.Color;

public class Patient {
    public int id;
    public int priority;        // Severity (1–5)
    public int arrivalTime;
    public int burstTime;
    public int remainingTime;
    public int waitingTime;
    public int completionTime;
    public int originalPriority;
    public boolean aged = false;
    public boolean isCompleted = false;
    public float vitalPhase = 0; // For ECG animation

    public Patient(int id, int priority, int arrivalTime, int burstTime) {
        this.id = id;
        this.priority = priority;
        this.originalPriority = priority;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.waitingTime = 0;
    }

    public Color getPriorityColor() {
        switch (priority) {
            case 5: return new Color(255, 51, 51); // Fast Red
            case 4: return new Color(255, 153, 51); // Orange
            case 3: return new Color(255, 255, 102); // Yellow
            case 2: return new Color(153, 255, 153); // Light Green
            case 1: return new Color(102, 255, 255); // Cyan
            default: return Color.WHITE;
        }
    }

    public void incrementWaitTime() {
        this.waitingTime++;
    }

    public void applyAging() {
        if (this.priority < 5) {
            this.priority++;
            this.aged = true;
        }
        this.waitingTime = 0;
    }
}
