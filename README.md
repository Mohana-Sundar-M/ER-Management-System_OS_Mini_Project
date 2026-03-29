# 🏥 OS-Based Emergency Room Management System

An advanced Java GUI simulation that demonstrates Operating System scheduling principles applied to a hospital emergency room environment.

## 🎯 Project Objective
Simulate how a hospital manages critical patients using:
- **Preemptive Priority Scheduling**
- **Process Preemption**
- **Aging (Starvation Prevention)**

## ✨ Key Features
- **Real-time Clinical Dashboard**: High-end medical visuals with animated ECG heart-rate monitors.
- **Dynamic Scheduling**: Immediate preemption when a high-severity patient is admitted.
- **Live Metrics HUD**: Instant calculation of **Average Waiting Time** and **Average Turnaround Time**.
- **Dual Table Tracking**: Dedicated views for the Ready Queue and Completed Treatments.
- **Simulation Speed Control**: Adjustable tick rate (100ms – 2s) for detailed observation.

## 🧠 OS Principles Demonstrated
- **Context Switching**: The state of patients is preserved when they are preempted by more critical arrivals.
- **Starvation Handling**: Long-waiting patients receive priority boosts via the Aging algorithm.
- **CPU Scheduling**: The Doctor acts as the "CPU", handling processes (patients) based on priority-driven algorithms.

## 🚀 How to Run

### Prerequisites
- Java JDK 21 or higher installed.

### Execution
1. **Clone the repository**:
   ```bash
   git clone https://github.com/Mohana-Sundar-M/ER-Management-System_OS_Mini_Project.git
   cd ER-Management-System_OS_Mini_Project
   ```
2. **Compile the source code**:
   ```powershell
   javac -d bin src\com\erscheduler\model\Patient.java src\com\erscheduler\engine\Scheduler.java src\com\erscheduler\ui\PatientBedPanel.java src\com\erscheduler\ui\ERSchedulerFrame.java src\com\erscheduler\Main.java
   ```
3. **Run the application**:
   ```powershell
   java -cp bin com.erscheduler.Main
   ```

## 📸 Screenshots
*(Visuals include a medical bed, real-time vitals monitor, and high-contrast clinical tables)*

---
**Built for OS Mini-Project Requirements**
