# PROJECT REPORT: OS-BASED EMERGENCY ROOM MANAGEMENT SYSTEM

## 1. PROJECT OBJECTIVE
The goal of this project is to simulate a Hospital Emergency Room (ER) scheduling system using core Operating System (OS) scheduling principles. It demonstrates how a CPU (the Doctor) handles multiple processes (Patients) with varying priorities (Severities) in a preemptive environment.

## 2. CORE OS PRINCIPLES USED

### 2.1 Preemptive Priority Scheduling
In this model, every patient is assigned a priority (1–5). The scheduler always picks the highest priority patient for treatment.
- **Rule**: If a new patient arrives with a higher priority than the one currently being treated, the current patient is **preempted** (paused and moved back to the queue).

### 2.2 Aging (Starvation Prevention)
Priority scheduling can lead to **Starvation**, where low-priority patients never get treated because high-priority patients keep arriving.
- **Solution**: Every 5 time units a patient spends in the queue, their priority is automatically increased (Aging), ensuring they eventually get treated.

### 2.3 Process Preemption
The system maintains the state of a preempted patient (`remainingTime`), allowing them to resume exactly where they left off once the "CPU" becomes available again.

---

## 3. ALGORITHM & LOGIC

### 3.1 Patient Admittance
When a patient is registered, they are added to a `pendingArrivals` list. If the simulation is running, they are immediately checked for arrival.

### 3.2 The Scheduling Loop (Tick Logic)
```java
public void tick() {
    currentTime++;
    
    // 1. Process Arrivals
    // Move patients from pending list to Ready Queue based on arrivalTime
    
    // 2. Apply Aging
    for (Patient p : readyQueue) {
        if (p.waitingTime >= 5) {
            p.priority++; // Increase severity
            p.waitingTime = 0; // Reset aging counter
        }
    }

    // 3. Preemption Check
    if (currentPatient != null && !readyQueue.isEmpty()) {
        Patient top = readyQueue.peek();
        if (top.priority > currentPatient.priority) {
            // Context Switch: Preempt current and load top
            readyQueue.add(currentPatient);
            currentPatient = readyQueue.poll();
        }
    }

    // 4. Execution
    if (currentPatient != null) {
        currentPatient.remainingTime--;
        if (currentPatient.remainingTime == 0) {
            // Move to Completed List
            currentPatient.isCompleted = true;
            currentPatient = null;
        }
    }
}
```

---

## 4. DATA STRUCTURE DESIGN
- **Priority Queue**: Used for the Ready Queue, ordered by `Priority` (descending) and `ArrivalTime` (ascending) as a tie-breaker.
- **List (ArrayList)**: To store all patients for final metric calculation and completed patients tracking.

## 5. OUTPUT METRICS
- **Turnaround Time (TAT)**: Total time spent in the system (`CompletionTime - ArrivalTime`).
- **Waiting Time (WT)**: Time spent waiting in the queue (`TAT - BurstTime`).
- **Average Metrics**: $\frac{\sum TAT}{N}$ and $\frac{\sum WT}{N}$ are displayed live in the HUD.

## 6. GUI FEATURES
- **Clinical Monitor**: Real-time ECG wave animation and vital sign simulation.
- **Dual Tracking**: Separate tables for pending and treated patients for complete transparency.
- **Simulation Control**: Real-time speed adjustment via slider.

---
**Author**: Mohana Sundar M
**Project**: OS Mini Project - Smart ER Scheduler
