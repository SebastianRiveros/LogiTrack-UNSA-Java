package com.unsa.logitrack;

import com.unsa.logitrack.controller.LogisticaController;
import com.unsa.logitrack.dao.DatabaseManager;
import com.unsa.logitrack.view.MainView;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.inicializarBD();
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            LogisticaController controller = new LogisticaController();
            new MainView(controller).setVisible(true);
        });
    }
}
