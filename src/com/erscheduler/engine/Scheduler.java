package com.erscheduler.engine;

import com.erscheduler.model.Patient;
import java.util.*;

public class Scheduler {
    private List<Patient> allPatients;
    private List<Patient> pendingArrivals;
    private PriorityQueue<Patient> readyQueue;
    private List<Patient> completedPatients;
    private Patient currentPatient;
    private int currentTime;
    private List<String> logs;

    public Scheduler() {
        reset();
    }

    public void reset() {
        this.allPatients = new ArrayList<>();
        this.pendingArrivals = new ArrayList<>();
        this.completedPatients = new ArrayList<>();
        this.readyQueue = new PriorityQueue<>((p1, p2) -> {
            if (p2.priority != p1.priority)
                return p2.priority - p1.priority;
            return p1.arrivalTime - p2.arrivalTime;
        });
        this.currentPatient = null;
        this.currentTime = 0;
        this.logs = new ArrayList<>();
        log("System Reset.");
    }

    public void addPatient(Patient p) {
        allPatients.add(p);
        pendingArrivals.add(p);
        log("Added Patient P" + p.id + " (Severity: " + p.priority + ")");
        // Attempt immediate preemption if simulation is "active"
        if (currentTime > 0) processArrivals(); 
    }

    private void processArrivals() {
        Iterator<Patient> it = pendingArrivals.iterator();
        while (it.hasNext()) {
            Patient p = it.next();
            if (p.arrivalTime <= currentTime + 1) { // Lookahead for immediate response
                readyQueue.add(p);
                log("P" + p.id + " arrived (Priority: " + p.priority + ")");
                it.remove();
            }
        }
        checkForPreemption();
    }

    public void checkForPreemption() {
        if (currentPatient != null && !readyQueue.isEmpty()) {
            Patient top = readyQueue.peek();
            if (top.priority > currentPatient.priority) {
                log("IMMEDIATE PREEMPT: P" + top.id + " preempts P" + currentPatient.id);
                readyQueue.add(currentPatient);
                currentPatient = readyQueue.poll();
            }
        } else if (currentPatient == null && !readyQueue.isEmpty()) {
            currentPatient = readyQueue.poll();
            log("P" + currentPatient.id + " assigned to Bed.");
        }
    }

    public void tick() {
        currentTime++;
        processArrivals();

        // 2. Aging Rule
        for (Patient p : readyQueue) {
            p.incrementWaitTime();
            if (p.waitingTime >= 5) {
                int oldPrio = p.priority;
                p.applyAging();
                log("AGING: P" + p.id + " priority " + oldPrio + " -> " + p.priority);
            }
        }

        // 3. Preemption Check
        if (currentPatient != null && !readyQueue.isEmpty()) {
            Patient top = readyQueue.peek();
            if (top.priority > currentPatient.priority) {
                log("PREEMPTION: P" + top.id + " (Prio: " + top.priority + ") preempts P" + currentPatient.id);
                readyQueue.add(currentPatient);
                currentPatient = null;
            }
        }

        // 4. Assign if idle
        if (currentPatient == null && !readyQueue.isEmpty()) {
            currentPatient = readyQueue.poll();
            log("P" + currentPatient.id + " shifted to Bed.");
        }

        // 5. Execution
        if (currentPatient != null) {
            currentPatient.remainingTime--;
            if (currentPatient.remainingTime <= 0) {
                currentPatient.completionTime = currentTime;
                currentPatient.isCompleted = true;
                completedPatients.add(currentPatient);
                log("P" + currentPatient.id + " treatment completed.");
                currentPatient = null;
            }
        }
    }

    private void log(String message) {
        logs.add("[" + currentTime + "] " + message);
    }

    public List<String> getLogs() { return logs; }
    public List<Patient> getReadyQueue() { return new ArrayList<>(readyQueue); }
    public List<Patient> getCompletedPatients() { return new ArrayList<>(completedPatients); }
    public Patient getCurrentPatient() { return currentPatient; }
    public int getCurrentTime() { return currentTime; }
    public List<Patient> getAllPatients() { return allPatients; }

    public double getAverageWaitingTime() {
        if (completedPatients.isEmpty()) return 0;
        return completedPatients.stream().mapToDouble(p -> (p.completionTime - p.arrivalTime) - p.burstTime).average().orElse(0);
    }

    public double getAverageTurnaroundTime() {
        if (completedPatients.isEmpty()) return 0;
        return completedPatients.stream().mapToDouble(p -> p.completionTime - p.arrivalTime).average().orElse(0);
    }
}
