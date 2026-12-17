package br.com.entregaja;

import br.com.entregaja.ui.LoginFrame;
import br.com.entregaja.ui.Theme;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class App {
    private App() { }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("Não foi possível aplicar o visual nativo: " + ex.getMessage());
        }
        Theme.applyDefaults();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
