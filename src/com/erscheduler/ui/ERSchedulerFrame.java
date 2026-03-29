package com.erscheduler.ui;

import com.erscheduler.engine.Scheduler;
import com.erscheduler.model.Patient;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class ERSchedulerFrame extends JFrame {
    private Scheduler scheduler;
    private Timer simulationTimer;
    private Timer animationTimer;
    private Set<Integer> registeredIds = new HashSet<>();

    private JTextField idField, timeField;
    private JComboBox<Integer> severityBox;
    private JTextArea logArea;
    private JTable queueTable, completedTable;
    private DefaultTableModel queueModel, completedModel;
    private PatientBedPanel bedPanel;
    private JLabel timerLabel, avgWaitLabel, avgTatLabel;
    private JSlider speedSlider;

    public ERSchedulerFrame() {
        this.scheduler = new Scheduler();
        setupGUI();
        setupTimers();
    }

    private void setupGUI() {
        setTitle("🏥 OS Based ER Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(new Color(10, 15, 20));
        setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL: Registration ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 12));
        topPanel.setBackground(new Color(30, 35, 45));
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(0, 150, 255)));

        idField = new JTextField(6);
        timeField = new JTextField(6);
        severityBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        JButton addBtn = new JButton("ADMIT PATIENT");
        addBtn.setBackground(new Color(0, 120, 215));
        addBtn.setForeground(Color.WHITE);

        topPanel.add(createLabel("ID:", Color.CYAN));
        topPanel.add(idField);
        topPanel.add(createLabel("SEVERITY:", Color.CYAN));
        topPanel.add(severityBox);
        topPanel.add(createLabel("DURATION:", Color.CYAN));
        topPanel.add(timeField);
        topPanel.add(addBtn);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER: Visualization & Tables ---
        JPanel centerGrid = new JPanel(new GridLayout(1, 3, 10, 0));
        centerGrid.setOpaque(false);

        // 1. Ready Queue
        queueModel = new DefaultTableModel(new String[]{"ID", "ARRV", "PRIO", "WAIT", "STAT"}, 0);
        queueTable = new JTable(queueModel);
        centerGrid.add(createTablePanel("READY QUEUE", queueTable, Color.ORANGE));

        // 2. Clinical Monitor & Bed
        JPanel visualCenter = new JPanel(new BorderLayout());
        visualCenter.setOpaque(false);
        bedPanel = new PatientBedPanel();
        visualCenter.add(bedPanel, BorderLayout.CENTER);
        
        timerLabel = new JLabel("TIME: 0", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Consolas", Font.BOLD, 45));
        timerLabel.setForeground(new Color(0, 255, 100));
        visualCenter.add(timerLabel, BorderLayout.NORTH);

        // Control Panel with Speed Slider
        JPanel ctrlArea = new JPanel(new BorderLayout());
        ctrlArea.setOpaque(false);
        
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnRow.setOpaque(false);
        btnRow.add(createControlBtn("START", new Color(40, 167, 69)));
        btnRow.add(createControlBtn("PAUSE", new Color(255, 193, 7)));
        btnRow.add(createControlBtn("RESET", new Color(220, 53, 69)));
        
        JPanel sliderRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sliderRow.setOpaque(false);
        speedSlider = new JSlider(100, 2000, 1000); // 100ms to 2s
        speedSlider.setInverted(true); // Left is faster
        speedSlider.setOpaque(false);
        sliderRow.add(createLabel("SIM SPEED:", Color.WHITE));
        sliderRow.add(speedSlider);
        
        ctrlArea.add(btnRow, BorderLayout.NORTH);
        ctrlArea.add(sliderRow, BorderLayout.SOUTH);
        visualCenter.add(ctrlArea, BorderLayout.SOUTH);

        centerGrid.add(visualCenter);

        // 3. Completed
        completedModel = new DefaultTableModel(new String[]{"ID", "TAT", "WAIT"}, 0);
        completedTable = new JTable(completedModel);
        centerGrid.add(createTablePanel("TREATED", completedTable, Color.GREEN));

        add(centerGrid, BorderLayout.CENTER);

        // --- FOOTER: HUD Stats & Logs ---
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(20, 20, 25));

        // HUD Stats
        JPanel hud = new JPanel(new GridLayout(1, 2, 20, 0));
        hud.setBackground(new Color(40, 45, 55));
        hud.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));
        avgWaitLabel = new JLabel("AVG WAITING TIME: 0.00", SwingConstants.CENTER);
        avgTatLabel = new JLabel("AVG TURNAROUND: 0.00", SwingConstants.CENTER);
        avgWaitLabel.setForeground(Color.YELLOW);
        avgTatLabel.setForeground(Color.CYAN);
        avgWaitLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        avgTatLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        hud.add(avgWaitLabel);
        hud.add(avgTatLabel);
        footer.add(hud, BorderLayout.NORTH);

        // Logs
        logArea = new JTextArea(8, 0);
        logArea.setEditable(false);
        logArea.setBackground(new Color(5, 5, 5));
        logArea.setForeground(new Color(0, 255, 50));
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder(null, "MEDICAL DATA STREAM", 0, 0, null, Color.WHITE));
        footer.add(logScroll, BorderLayout.CENTER);

        add(footer, BorderLayout.SOUTH);

        // --- ACTIONS ---
        addBtn.addActionListener(e -> registerPatient());
        ((JButton)btnRow.getComponent(0)).addActionListener(e -> simulationTimer.start());
        ((JButton)btnRow.getComponent(1)).addActionListener(e -> simulationTimer.stop());
        ((JButton)btnRow.getComponent(2)).addActionListener(e -> resetSystem());
        speedSlider.addChangeListener(e -> simulationTimer.setDelay(speedSlider.getValue()));
    }

    private JPanel createTablePanel(String title, JTable table, Color titleColor) {
        styleTable(table);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(titleColor, 2), title, 0, 0, null, titleColor));
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void styleTable(JTable table) {
        table.setBackground(new Color(20, 25, 30));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(40, 45, 50));
        table.setRowHeight(30);
        table.getTableHeader().setBackground(new Color(60, 65, 70));
        table.getTableHeader().setForeground(Color.WHITE);
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(r);
    }

    private JLabel createLabel(String text, Color col) {
        JLabel l = new JLabel(text);
        l.setForeground(col);
        return l;
    }

    private JButton createControlBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(100, 35));
        return b;
    }

    private void registerPatient() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            int burst = Integer.parseInt(timeField.getText().trim());
            if (id <= 0 || burst <= 0) throw new Exception();
            if (registeredIds.contains(id)) {
                JOptionPane.showMessageDialog(this, "Duplicate ID!");
                return;
            }
            
            scheduler.addPatient(new Patient(id, (int) severityBox.getSelectedItem(), scheduler.getCurrentTime() + 1, burst));
            registeredIds.add(id);
            idField.setText("");
            timeField.setText("");
            
            // Critical: Immediate feedback
            updateUIState();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid admitted data!");
        }
    }

    private void resetSystem() {
        scheduler.reset();
        registeredIds.clear();
        simulationTimer.stop();
        logArea.setText("");
        updateUIState();
    }

    private void setupTimers() {
        simulationTimer = new Timer(1000, e -> {
            scheduler.tick();
            updateUIState();
        });
        animationTimer = new Timer(50, e -> bedPanel.updateAnimation());
        animationTimer.start();
    }

    private void updateUIState() {
        SwingUtilities.invokeLater(() -> {
            timerLabel.setText("TIME: " + scheduler.getCurrentTime());
            bedPanel.setPatient(scheduler.getCurrentPatient());
            
            // Live Stats
            avgWaitLabel.setText(String.format("AVG WAITING TIME: %.2f", scheduler.getAverageWaitingTime()));
            avgTatLabel.setText(String.format("AVG TURNAROUND: %.2f", scheduler.getAverageTurnaroundTime()));

            // Tables
            syncTable(queueModel, scheduler.getReadyQueue(), true);
            syncCompleted();

            // Instant Logs
            List<String> logs = scheduler.getLogs();
            logArea.setText("");
            for (String l : logs) logArea.append(l + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void syncTable(DefaultTableModel model, List<Patient> list, boolean isQueue) {
        model.setRowCount(0);
        for (Patient p : list) {
            if (isQueue) model.addRow(new Object[]{p.id, p.arrivalTime, p.priority, p.waitingTime, p.aged ? "AGED" : "Queued"});
        }
    }

    private void syncCompleted() {
        completedModel.setRowCount(0);
        for (Patient p : scheduler.getCompletedPatients()) {
            int tat = p.completionTime - p.arrivalTime;
            int wait = tat - p.burstTime;
            completedModel.addRow(new Object[]{p.id, tat, wait});
        }
    }
}
