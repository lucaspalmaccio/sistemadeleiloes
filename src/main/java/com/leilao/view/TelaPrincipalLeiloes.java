package com.leilao.view;

import com.leilao.dao.*;
import com.leilao.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaPrincipalLeiloes extends JFrame {
    private JTable tabela;
    private DefaultTableModel modelo;
    private ILeilaoDAO leilaoDAO = new LeilaoDAOImpl();
    private ILanceDAO lanceDAO = new LanceDAOImpl();
    private Comprador usuarioLogado;

    public TelaPrincipalLeiloes() {
        setTitle("Sistema de Leilões - MVP");
        setSize(850, 600); // Largura ajustada para caber os botões
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centraliza na tela
        setLayout(new BorderLayout());

        // --- SIMULAÇÃO DE LOGIN ---
        // Estamos usando o ID 2 fixo. Certifique-se que existe um usuario com ID 2 no seu banco!
        usuarioLogado = new Comprador("Aluno Teste", "aluno@email.com");
        usuarioLogado.setId(2);
        // --------------------------

        inicializarComponentes();
        carregarDados();
    }

    private void inicializarComponentes() {
        // Topo
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelTopo.add(new JLabel("Usuário Logado: " + usuarioLogado.getNome()));
        add(painelTopo, BorderLayout.NORTH);

        // Centro (Tabela)
        String[] colunas = {"ID", "Item", "Valor Inicial", "Fim do Leilão"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Rodapé (Botões)
        JPanel painelBotoes = new JPanel();

        JButton btnAtualizar = new JButton("Atualizar Lista");
        JButton btnLance = new JButton("DAR LANCE");
        JButton btnNovo = new JButton("Novo Leilão");
        JButton btnExcluir = new JButton("Excluir"); // BOTÃO NOVO

        // Estilização dos Botões
        btnLance.setBackground(new Color(50, 205, 50)); // Verde
        btnLance.setForeground(Color.WHITE);

        btnNovo.setBackground(new Color(70, 130, 180)); // Azul
        btnNovo.setForeground(Color.WHITE);

        btnExcluir.setBackground(new Color(220, 20, 60)); // Vermelho
        btnExcluir.setForeground(Color.WHITE);

        // Eventos (Ações dos botões)
        btnAtualizar.addActionListener(e -> carregarDados());
        btnLance.addActionListener(e -> acaoDarLance());
        btnNovo.addActionListener(e -> new TelaCadastroLeilao().setVisible(true));

        // Ação de Excluir
        btnExcluir.addActionListener(e -> acaoExcluir());

        painelBotoes.add(btnAtualizar);
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnLance);
        painelBotoes.add(btnExcluir);

        add(painelBotoes, BorderLayout.SOUTH);
    }

    private void carregarDados() {
        modelo.setRowCount(0); // Limpa a tabela antes de recarregar
        try {
            List<Leilao> lista = leilaoDAO.buscarAbertos();
            for (Leilao l : lista) {
                Object[] linha = {
                        l.getId(),
                        l.getItem().getNome(),
                        l.getValorInicial(),
                        l.getDataFim()
                };
                modelo.addRow(linha);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar dados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void acaoDarLance() {
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um leilão na tabela primeiro!");
            return;
        }

        int idLeilao = (int) modelo.getValueAt(linhaSelecionada, 0);

        try {
            Leilao leilao = leilaoDAO.buscarPorId(idLeilao);

            if (leilao == null) {
                JOptionPane.showMessageDialog(this, "Erro: Leilão não encontrado.");
                return;
            }

            TelaDetalheLeilao dialog = new TelaDetalheLeilao(this, leilao, usuarioLogado);
            dialog.setVisible(true);

            if (dialog.isLanceRealizado()) {
                carregarDados();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir detalhes: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // --- LÓGICA DO BOTÃO EXCLUIR ---
    private void acaoExcluir() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um leilão para excluir!");
            return;
        }

        int id = (int) modelo.getValueAt(linha, 0);
        String nomeItem = (String) modelo.getValueAt(linha, 1);

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja EXCLUIR o leilão do item: " + nomeItem + "?\nIsso apagará todos os lances também.",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                leilaoDAO.deletar(id);
                JOptionPane.showMessageDialog(this, "Leilão excluído com sucesso!");
                carregarDados(); // Atualiza a tabela
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir: " + ex.getMessage());
            }
        }
    }
}