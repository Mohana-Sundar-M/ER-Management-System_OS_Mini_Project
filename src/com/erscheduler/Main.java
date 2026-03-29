package com.erscheduler;

import com.erscheduler.ui.ERSchedulerFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ERSchedulerFrame().setVisible(true);
        });
    }
}
