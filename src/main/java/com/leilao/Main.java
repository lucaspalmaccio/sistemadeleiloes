package com.leilao;

import com.leilao.view.TelaLogin;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Inicia a interface gráfica na thread correta do Swing
        SwingUtilities.invokeLater(() -> {
            try {
                // Tenta usar o visual nativo do sistema operacional (Windows/Linux/Mac)
                // Isso deixa os botões e campos mais bonitos
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                // Abre a tela de Login em vez da Principal
                new TelaLogin().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}