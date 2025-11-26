package com.leilao.view;

import com.leilao.dao.IUsuarioDAO;
import com.leilao.dao.UsuarioDAOImpl;
import com.leilao.model.Usuario;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class TelaLogin extends JFrame {

    private JTextField txtEmail;
    private JPasswordField txtSenha;
    private IUsuarioDAO usuarioDAO = new UsuarioDAOImpl();

    public TelaLogin() {
        setTitle("Login - Leilões");
        // Aumentei a altura da janela para 280 (era 220) para caber os campos maiores
        setSize(350, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centraliza na tela
        setResizable(false);
        setLayout(new BorderLayout());

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // --- Painel Central (Campos) ---
        // Aumentei o espaçamento vertical entre os campos para 10px
        JPanel painelCampos = new JPanel(new GridLayout(4, 1, 5, 10));
        painelCampos.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel lblTitulo = new JLabel("Acesso ao Sistema");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        // Campos de E-mail
        JPanel pnlEmail = new JPanel(new BorderLayout());
        pnlEmail.add(new JLabel("E-mail:"), BorderLayout.NORTH);

        txtEmail = new JTextField("aluno@email.com");
        // AUMENTO DA CAIXA: Fonte maior (14px) e altura fixa (35px)
        txtEmail.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtEmail.setPreferredSize(new Dimension(0, 35));
        txtEmail.setMargin(new Insets(2, 5, 2, 5)); // Margem interna (padding)

        pnlEmail.add(txtEmail, BorderLayout.CENTER);

        // Campos de Senha
        JPanel pnlSenha = new JPanel(new BorderLayout());
        pnlSenha.add(new JLabel("Senha:"), BorderLayout.NORTH);

        txtSenha = new JPasswordField("123456");
        // AUMENTO DA CAIXA: Fonte maior (14px) e altura fixa (35px)
        txtSenha.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtSenha.setPreferredSize(new Dimension(0, 35));
        txtSenha.setMargin(new Insets(2, 5, 2, 5)); // Margem interna (padding)

        pnlSenha.add(txtSenha, BorderLayout.CENTER);

        painelCampos.add(lblTitulo);
        painelCampos.add(pnlEmail);
        painelCampos.add(pnlSenha);

        add(painelCampos, BorderLayout.CENTER);

        // --- Botão Entrar ---
        JButton btnEntrar = new JButton("ENTRAR");
        btnEntrar.setBackground(new Color(70, 130, 180)); // Azul
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFont(new Font("Arial", Font.BOLD, 14));
        btnEntrar.setPreferredSize(new Dimension(0, 45)); // Botão também mais alto

        btnEntrar.addActionListener(e -> realizarLogin());

        add(btnEntrar, BorderLayout.SOUTH);
    }

    private void realizarLogin() {
        String email = txtEmail.getText();
        String senha = new String(txtSenha.getPassword());

        try {
            // 1. Busca o usuário no banco pelo e-mail
            Usuario usuario = usuarioDAO.buscarPorEmail(email);

            if (usuario != null) {
                // USUÁRIO ENCONTRADO!
                JOptionPane.showMessageDialog(this, "Bem-vindo, " + usuario.getNome() + "!");

                // 2. Abre a Tela Principal
                new TelaPrincipalLeiloes().setVisible(true);

                // 3. Fecha a tela de Login
                this.dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Usuário não encontrado!\nVerifique o e-mail.", "Erro de Acesso", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro de conexão com o banco: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}