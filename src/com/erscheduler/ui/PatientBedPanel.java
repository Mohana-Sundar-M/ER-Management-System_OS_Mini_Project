package com.erscheduler.ui;

import com.erscheduler.model.Patient;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class PatientBedPanel extends JPanel {
    private Patient patient;
    private float ecgOffset = 0;

    public PatientBedPanel() {
        setPreferredSize(new Dimension(500, 400));
        setBackground(new Color(10, 15, 20)); // Deep dark blue-black
    }

    public void setPatient(Patient p) {
        this.patient = p;
        repaint();
    }

    public void updateAnimation() {
        ecgOffset += 5;
        if (patient != null) {
            patient.vitalPhase += 0.1f;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // 1. Draw Medical Background/Floor
        GradientPaint floorBatch = new GradientPaint(0, h/2, new Color(20, 30, 40), 0, h, new Color(10, 15, 20));
        g2.setPaint(floorBatch);
        g2.fillRect(0, h/2, w, h/2);

        // 2. Draw Advanced Medical Bed
        drawMedicalBed(g2, w/2 - 120, h/2 + 20);

        // 3. Draw Patient on Bed
        if (patient != null) {
            drawPatientOnBed(g2, w/2 - 120, h/2 + 20, patient);
        }

        // 4. Draw Clinical Monitor (Top Right)
        drawMedicalMonitor(g2, w - 220, 30, 200, 150);
    }

    private void drawMedicalBed(Graphics2D g2, int x, int y) {
        // Main bed frame
        g2.setColor(new Color(80, 90, 100));
        g2.fill(new RoundRectangle2D.Double(x, y - 10, 240, 20, 10, 10)); // Base
        g2.setColor(new Color(200, 210, 220));
        g2.fill(new RoundRectangle2D.Double(x + 10, y - 25, 220, 15, 5, 5)); // Mattress
        
        // Bed railings
        g2.setStroke(new BasicStroke(3));
        g2.setColor(new Color(150, 160, 170));
        g2.draw(new Line2D.Double(x + 20, y - 25, x + 20, y - 45));
        g2.draw(new Line2D.Double(x + 220, y - 25, x + 220, y - 45));
        g2.draw(new Line2D.Double(x + 20, y - 45, x + 220, y - 45));

        // Wheels
        g2.setColor(Color.BLACK);
        g2.fillOval(x + 30, y + 10, 15, 15);
        g2.fillOval(x + 190, y + 10, 15, 15);
    }

    private void drawPatientOnBed(Graphics2D g2, int x, int y, Patient p) {
        Color pColor = p.getPriorityColor();
        
        // Head
        g2.setColor(new Color(240, 200, 180)); // Skin tone
        g2.fillOval(x + 180, y - 55, 35, 35);
        
        // Body (under blanket)
        g2.setColor(new Color(100, 150, 255)); // Hospital gown blue
        g2.fill(new RoundRectangle2D.Double(x + 30, y - 40, 160, 30, 10, 10));
        
        // Blanket
        g2.setColor(new Color(240, 240, 255, 200));
        g2.fill(new RoundRectangle2D.Double(x + 20, y - 35, 150, 25, 5, 5));

        // UI Label
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.drawString("PATIENT P" + p.id, x + 80, y + 50);
        
        // Priority Indicator on patient
        g2.setColor(pColor);
        g2.fillOval(x + 190, y - 70, 10, 10);
    }

    private void drawMedicalMonitor(Graphics2D g2, int x, int y, int w, int h) {
        // Border/Frame
        g2.setColor(new Color(40, 40, 45));
        g2.fillRoundRect(x, y, w, h, 15, 15);
        g2.setColor(Color.DARK_GRAY);
        g2.drawRoundRect(x, y, w, h, 15, 15);

        // Screen
        g2.setColor(new Color(5, 10, 5));
        g2.fillRoundRect(x + 10, y + 10, w - 20, h - 20, 10, 10);

        if (patient != null) {
            // ECG Wave
            g2.setColor(new Color(0, 255, 50));
            g2.setStroke(new BasicStroke(2));
            Path2D.Double path = new Path2D.Double();
            path.moveTo(x + 10, y + h/2);
            for (int i = 0; i < w - 20; i++) {
                double waveX = i;
                double val = Math.sin((waveX + ecgOffset) * 0.1) * 10;
                // Add "Heartbeat" spike
                if ((int)(waveX + ecgOffset) % 100 < 10) {
                    val -= 30;
                }
                path.lineTo(x+10+i, y + h/2 + val);
            }
            g2.draw(path);

            // Vitals text
            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Monospaced", Font.BOLD, 16));
            g2.drawString("HR: " + (70 + (int)(Math.sin(ecgOffset*0.05)*5)), x + 120, y + 30);
            g2.setColor(Color.CYAN);
            g2.drawString("SPO2: 98%", x + 120, y + 50);
            
            // Priority Tag
            g2.setColor(patient.getPriorityColor());
            g2.drawString("LVL: " + patient.priority, x + 20, y + 30);
        } else {
            g2.setColor(Color.RED);
            g2.setFont(new Font("Monospaced", Font.BOLD, 14));
            g2.drawString("NO SIGNAL", x + 60, y + h/2);
        }
    }
}
