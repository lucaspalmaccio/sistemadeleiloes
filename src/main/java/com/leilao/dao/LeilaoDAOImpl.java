package com.leilao.dao;

import com.leilao.db.ConexaoBD;
import com.leilao.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeilaoDAOImpl implements ILeilaoDAO {

    // --- CREATE (SALVAR) ---
    @Override
    public void salvar(Leilao leilao) throws SQLException {
        String sql = "INSERT INTO leilao (item_id, valor_inicial, data_inicio, data_fim, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, leilao.getItem().getId());
            ps.setBigDecimal(2, leilao.getValorInicial());
            ps.setTimestamp(3, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setTimestamp(4, Timestamp.valueOf(leilao.getDataFim()));
            ps.setString(5, leilao.getStatus().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    leilao.setId(rs.getInt(1));
                }
            }
        }
    }

    // --- UPDATE (ATUALIZAR) ---
    @Override
    public void atualizar(Leilao leilao) throws SQLException {
        String sql = "UPDATE leilao SET valor_inicial = ?, status = ? WHERE id = ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, leilao.getValorInicial());
            ps.setString(2, leilao.getStatus().name());
            ps.setInt(3, leilao.getId());

            ps.executeUpdate();
        }
    }

    // --- DELETE (REMOVER) - CORRIGE O SEU ERRO ---
    @Override
    public void deletar(int id) throws SQLException {
        // Primeiro removemos os lances para evitar erro de chave estrangeira
        String sqlLances = "DELETE FROM lance WHERE leilao_id = ?";
        String sqlLeilao = "DELETE FROM leilao WHERE id = ?";

        try (Connection conn = ConexaoBD.getConexao()) {
            conn.setAutoCommit(false); // Inicia transação

            try {
                // 1. Remove lances vinculados
                try (PreparedStatement ps1 = conn.prepareStatement(sqlLances)) {
                    ps1.setInt(1, id);
                    ps1.executeUpdate();
                }

                // 2. Remove o leilão
                try (PreparedStatement ps2 = conn.prepareStatement(sqlLeilao)) {
                    ps2.setInt(1, id);
                    ps2.executeUpdate();
                }

                conn.commit(); // Confirma as mudanças
            } catch (SQLException e) {
                conn.rollback(); // Desfaz se der erro
                throw e;
            }
        }
    }

    // --- READ (LEITURA) ---
    @Override
    public List<Leilao> buscarTodos() throws SQLException {
        String sql = "SELECT l.*, i.nome as item_nome FROM leilao l JOIN item i ON l.item_id = i.id";
        return buscarLista(sql);
    }

    @Override
    public List<Leilao> buscarAbertos() throws SQLException {
        String sql = "SELECT l.*, i.nome as item_nome FROM leilao l JOIN item i ON l.item_id = i.id WHERE l.status = 'ABERTO'";
        return buscarLista(sql);
    }

    // Método auxiliar privado para reaproveitar código de busca
    private List<Leilao> buscarLista(String sql) throws SQLException {
        List<Leilao> lista = new ArrayList<>();
        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarLeilao(rs));
            }
        }
        return lista;
    }

    @Override
    public Leilao buscarPorId(int id) throws SQLException {
        String sql = "SELECT l.*, i.nome as item_nome FROM leilao l JOIN item i ON l.item_id = i.id WHERE l.id = ?";
        Leilao leilao = null;

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    leilao = montarLeilao(rs);
                }
            }

            // Carrega os lances para validar regras de negócio
            if (leilao != null) {
                carregarLances(conn, leilao);
            }
        }
        return leilao;
    }

    private void carregarLances(Connection conn, Leilao leilao) throws SQLException {
        String sql = "SELECT * FROM lance WHERE leilao_id = ? ORDER BY valor ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, leilao.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comprador c = new Comprador();
                    c.setId(rs.getInt("comprador_id"));
                    Lance lance = new Lance(c, rs.getBigDecimal("valor"));
                    leilao.getLances().add(lance);
                }
            }
        }
    }

    private Leilao montarLeilao(ResultSet rs) throws SQLException {
        Leilao l = new Leilao();
        l.setId(rs.getInt("id"));
        l.setValorInicial(rs.getBigDecimal("valor_inicial"));
        l.setStatus(StatusLeilao.valueOf(rs.getString("status")));
        l.setDataFim(rs.getTimestamp("data_fim").toLocalDateTime());

        Item i = new Item(rs.getString("item_nome"));
        i.setId(rs.getInt("item_id"));
        l.setItem(i);

        return l;
    }
}