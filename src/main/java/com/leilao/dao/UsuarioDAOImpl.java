package com.leilao.dao;

import com.leilao.db.ConexaoBD;
import com.leilao.model.Comprador;
import com.leilao.model.Usuario;
import com.leilao.model.Vendedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAOImpl implements IUsuarioDAO {

    @Override
    public void salvar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuario (nome, email, senha, tipo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, "123456"); // Senha padrão para o MVP

            // Define o tipo baseado na classe (Polimorfismo)
            String tipo = (usuario instanceof Vendedor) ? "VENDEDOR" : "COMPRADOR";
            ps.setString(4, tipo);

            ps.executeUpdate();

            // Recupera o ID gerado
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE id = ?";
        Usuario usuario = null;

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario = montarUsuario(rs);
                }
            }
        }
        return usuario;
    }

    @Override
    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE email = ?";
        Usuario usuario = null;

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario = montarUsuario(rs);
                }
            }
        }
        return usuario;
    }

    @Override
    public List<Usuario> buscarTodos() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuario";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(montarUsuario(rs));
            }
        }
        return usuarios;
    }

    @Override
    public void atualizar(Usuario usuario) throws SQLException {
        String sql = "UPDATE usuario SET nome = ?, email = ? WHERE id = ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setInt(3, usuario.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void deletar(int id) throws SQLException {
        // CUIDADO: Se o usuário tiver lances ou itens, isso vai dar erro de chave estrangeira (FK).
        // Para um MVP rápido, assumimos que só deletamos usuários "virgens".
        // Caso contrário, precisaríamos deletar lances e itens antes.
        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Método auxiliar para transformar ResultSet em Objeto (Evita repetição)
    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        String nome = rs.getString("nome");
        String email = rs.getString("email");
        int id = rs.getInt("id");

        Usuario u;
        if ("VENDEDOR".equalsIgnoreCase(tipo)) {
            u = new Vendedor(nome, email);
        } else {
            u = new Comprador(nome, email);
        }
        u.setId(id);
        return u;
    }
}