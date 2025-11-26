package com.leilao.view;

import com.leilao.dao.ILeilaoDAO;
import com.leilao.dao.ItemDAOImpl;
import com.leilao.dao.LeilaoDAOImpl;
import com.leilao.model.Item;
import com.leilao.model.Leilao;
import com.leilao.model.StatusLeilao;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TelaCadastroLeilao extends JFrame {

    private JTextField txtNomeItem;
    private JTextField txtDescricaoItem;
    private JTextField txtValorInicial;
    private JTextField txtDiasDuracao;

    private ILeilaoDAO leilaoDAO = new LeilaoDAOImpl();
    private ItemDAOImpl itemDAO = new ItemDAOImpl(); // DAO para salvar o Item novo

    public TelaCadastroLeilao() {
        setTitle("Novo Leilão e Produto");
        setSize(400, 400); // Janela um pouco maior para caber os campos novos
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 2, 10, 10)); // Mais linhas no layout

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // --- CAMPOS DO PRODUTO (ITEM) ---
        add(new JLabel("Nome do Produto:"));
        txtNomeItem = new JTextField();
        add(txtNomeItem);

        add(new JLabel("Descrição Detalhada:"));
        txtDescricaoItem = new JTextField();
        add(txtDescricaoItem);

        // --- CAMPOS DO LEILÃO ---
        add(new JLabel("Valor Inicial (R$):"));
        txtValorInicial = new JTextField();
        add(txtValorInicial);

        add(new JLabel("Duração (Dias):"));
        txtDiasDuracao = new JTextField("7"); // Padrão 7 dias
        add(txtDiasDuracao);

        add(new JLabel("")); // Espaço vazio para alinhar

        // Botão Salvar
        JButton btnSalvar = new JButton("CADASTRAR TUDO");
        btnSalvar.setBackground(new Color(50, 205, 50)); // Verde
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFont(new Font("Arial", Font.BOLD, 12));

        btnSalvar.addActionListener(e -> salvarTudo());
        add(btnSalvar);
    }

    private void salvarTudo() {
        try {
            // 1. Coleta dados do ITEM
            String nome = txtNomeItem.getText();
            String desc = txtDescricaoItem.getText();

            if (nome.isEmpty() || txtValorInicial.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha pelo menos o Nome e o Valor!");
                return;
            }

            // 2. Cria e Salva o Item no Banco (para gerar o ID)
            Item novoItem = new Item(nome);
            novoItem.setDescricao(desc);
            itemDAO.salvar(novoItem); // O ID é preenchido automaticamente aqui dentro

            // 3. Coleta dados do LEILÃO
            BigDecimal valor = new BigDecimal(txtValorInicial.getText());
            int dias = Integer.parseInt(txtDiasDuracao.getText());

            // 4. Cria o Leilão vinculado ao Item recém-criado
            Leilao leilao = new Leilao();
            leilao.setItem(novoItem);
            leilao.setValorInicial(valor);
            leilao.setStatus(StatusLeilao.ABERTO);
            leilao.setDataFim(LocalDateTime.now().plusDays(dias));

            // 5. Salva o Leilão
            leilaoDAO.salvar(leilao);

            JOptionPane.showMessageDialog(this, "Leilão criado com sucesso!");
            dispose(); // Fecha a janela

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Erro de formato: Valor ou Dias inválidos.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}