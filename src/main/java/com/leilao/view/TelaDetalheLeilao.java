package com.leilao.view;

import com.leilao.dao.ILanceDAO;
import com.leilao.dao.LanceDAOImpl;
import com.leilao.exception.RegraNegocioException;
import com.leilao.model.Comprador;
import com.leilao.model.Lance;
import com.leilao.model.Leilao;
import com.leilao.model.Usuario;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class TelaDetalheLeilao extends JDialog {

    private Leilao leilao;
    private Usuario usuarioLogado;
    private ILanceDAO lanceDAO = new LanceDAOImpl();
    private boolean lanceRealizado = false; // Flag para saber se atualiza a lista principal

    private JLabel lblItem;
    private JLabel lblDescricao;
    private JLabel lblValorAtual;
    private JTextField txtLance;

    public TelaDetalheLeilao(Frame parent, Leilao leilao, Usuario usuarioLogado) {
        super(parent, "Detalhes do Leilão", true); // true = Modal (bloqueia janela pai)
        this.leilao = leilao;
        this.usuarioLogado = usuarioLogado;

        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // --- Painel Central (Informações) ---
        JPanel painelDados = new JPanel();
        painelDados.setLayout(new BoxLayout(painelDados, BoxLayout.Y_AXIS));
        painelDados.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblItem = new JLabel(leilao.getItem().getNome());
        lblItem.setFont(new Font("Arial", Font.BOLD, 18));
        lblItem.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblDescricao = new JLabel(leilao.getItem().getDescricao() != null ? leilao.getItem().getDescricao() : "Sem descrição");
        lblDescricao.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Calcula qual valor mostrar (Inicial ou Último Lance)
        BigDecimal valorRef = leilao.getValorInicial();
        if (!leilao.getLances().isEmpty()) {
            valorRef = leilao.getLances().get(leilao.getLances().size() - 1).getValor();
        }

        lblValorAtual = new JLabel("Lance Atual: R$ " + valorRef);
        lblValorAtual.setFont(new Font("Arial", Font.BOLD, 14));
        lblValorAtual.setForeground(new Color(0, 100, 0)); // Verde escuro
        lblValorAtual.setAlignmentX(Component.CENTER_ALIGNMENT);

        painelDados.add(lblItem);
        painelDados.add(Box.createRigidArea(new Dimension(0, 10))); // Espaçamento
        painelDados.add(lblDescricao);
        painelDados.add(Box.createRigidArea(new Dimension(0, 20)));
        painelDados.add(lblValorAtual);

        add(painelDados, BorderLayout.CENTER);

        // --- Painel Inferior (Ação de Lance) ---
        JPanel painelLance = new JPanel(new FlowLayout());
        painelLance.setBorder(BorderFactory.createTitledBorder("Seu Lance"));

        painelLance.add(new JLabel("R$:"));
        txtLance = new JTextField(10);

        JButton btnConfirmar = new JButton("Confirmar Lance");
        btnConfirmar.setBackground(new Color(50, 205, 50));
        btnConfirmar.setForeground(Color.WHITE);

        btnConfirmar.addActionListener(e -> realizarLance());

        painelLance.add(txtLance);
        painelLance.add(btnConfirmar);

        add(painelLance, BorderLayout.SOUTH);
    }

    private void realizarLance() {
        try {
            BigDecimal valor = new BigDecimal(txtLance.getText());
            Lance novoLance = new Lance((Comprador) usuarioLogado, valor);

            // 1. Validação (Regra de Negócio)
            leilao.darLance(novoLance);

            // 2. Persistência
            lanceDAO.salvar(novoLance, leilao.getId());

            JOptionPane.showMessageDialog(this, "Lance realizado com sucesso!");
            this.lanceRealizado = true;
            dispose(); // Fecha a tela

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Digite um valor numérico válido (ex: 200.00)");
        } catch (RegraNegocioException e) {
            JOptionPane.showMessageDialog(this, "Aviso: " + e.getMessage(), "Regra de Leilão", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro técnico: " + e.getMessage());
        }
    }

    public boolean isLanceRealizado() {
        return lanceRealizado;
    }
}