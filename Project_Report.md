# COMPREHENSIVE PROJECT REPORT: OS-BASED ER MANAGEMENT SYSTEM

## 1. PROJECT OVERVIEW
The **Smart Emergency Room Management System (SERMS)** is a high-performance Java simulation designed to model advanced Operating System (OS) scheduling principles. It maps clinical emergency scenarios to CPU scheduling logic, specifically focusing on **Preemptive Priority Scheduling**, **Aging**, and **Context Switching**.

---

## 2. SYSTEM LOGIC & ALGORITHMS

### 2.1 Preemptive Priority Scheduling
The core algorithm is a **Fixed-Priority Preemptive Scheduler**. Every "Process" (Patient) has a priority from 1 to 5.
- **Selection**: The scheduler always picks the process with the highest priority from the `Ready Queue`.
- **Preemption**: When a new process arrives, if its priority is strictly higher than the currently running process, the current process is interrupted, its state is saved, and the new process is loaded onto the "CPU" (the Doctor).

### 2.2 Aging (Starvation Prevention)
To solve the **Starvation Problem** inherent in priority scheduling, an **Aging Algorithm** is implemented:
- **Condition**: If a process remains in the `Ready Queue` for $\ge 5$ clock ticks.
- **Action**: Increment its priority level by 1 and reset its wait counter.
- **Result**: Low-priority processes eventually gain enough priority to be served.

### 2.3 Success-Based Preemption (Immediate Feedback)
In V3, we implemented **Immediate Preemption**. Unlike standard schedulers that wait for the next clock tick, this system triggers a re-evaluation the moment a new patient is admitted, ensuring zero latency for critical care.

---

## 3. CORE SOURCE CODE

### 3.1 The Model: Patient.java
This class maintains the state of each process, including its execution progress and vital signals for the GUI.

```java
package com.erscheduler.model;
import java.awt.Color;

public class Patient {
    public int id, priority, arrivalTime, burstTime, remainingTime, waitingTime, completionTime;
    public boolean aged = false, isCompleted = false;
    public float vitalPhase = 0;

    public Patient(int id, int priority, int arrivalTime, int burstTime) {
        this.id = id;
        this.priority = priority;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }

    public Color getPriorityColor() {
        switch (priority) {
            case 5: return new Color(255, 51, 51);  // Critical Red
            case 4: return new Color(255, 153, 51); // Orange
            case 3: return new Color(255, 255, 102);// Yellow
            case 2: return new Color(153, 255, 153);// Green
            default: return new Color(102, 255, 255);// Cyan
        }
    }

    public void applyAging() {
        if (this.priority < 5) {
            this.priority++;
            this.aged = true;
        }
        this.waitingTime = 0;
    }
}
```

### 3.2 The Engine: Scheduler.java
The heart of the system, implementing the `tick()` logic and preemption checks.

```java
package com.erscheduler.engine;
import com.erscheduler.model.Patient;
import java.util.*;

public class Scheduler {
    private List<Patient> allPatients, pendingArrivals, completedPatients;
    private PriorityQueue<Patient> readyQueue;
    private Patient currentPatient;
    private int currentTime = 0;

    public Scheduler() {
        this.readyQueue = new PriorityQueue<>((p1, p2) -> {
            if (p2.priority != p1.priority) return p2.priority - p1.priority;
            return p1.arrivalTime - p2.arrivalTime; // First-Come-First-Served for same priority
        });
        reset();
    }

    public void tick() {
        currentTime++;
        processArrivals();

        // 1. Aging Logic
        for (Patient p : readyQueue) {
            p.waitingTime++;
            if (p.waitingTime >= 5) p.applyAging();
        }

        // 2. Preemption & Execution
        if (currentPatient != null) {
            currentPatient.remainingTime--;
            if (currentPatient.remainingTime <= 0) {
                currentPatient.completionTime = currentTime;
                currentPatient.isCompleted = true;
                completedPatients.add(currentPatient);
                currentPatient = null;
            }
        }
        checkForPreemption();
    }

    public void checkForPreemption() {
        if (!readyQueue.isEmpty()) {
            Patient top = readyQueue.peek();
            if (currentPatient == null || top.priority > currentPatient.priority) {
                if (currentPatient != null) readyQueue.add(currentPatient);
                currentPatient = readyQueue.poll();
            }
        }
    }
}
```

---

## 4. METRICS CALCULATION
The system calculates performance metrics using standard OS formulas:

1.  **Turnaround Time (TAT)**: $TAT = CompletionTime - ArrivalTime$
2.  **Waiting Time (WT)**: $WT = TurnaroundTime - BurstTime$
3.  **Average WT**: $\frac{\sum WT}{Total Patients}$
4.  **Average TAT**: $\frac{\sum TAT}{Total Patients}$

## 5. GUI & VISUALIZATION
- **Medical Monitor**: Uses `Graphics2D` and `Path2D` to draw an animated ECG wave using a Sine-wave function with randomized "heartbeat" spikes.
- **Swing Timers**: Two timers run concurrently: one for the 1Hz simulation logic and one for the 20Hz UI animations.

---
**Report Finalized**: March 29, 2026
**Project Author**: Mohana Sundar M
**Repository**: [GitHub Link](https://github.com/Mohana-Sundar-M/ER-Management-System_OS_Mini_Project.git)
