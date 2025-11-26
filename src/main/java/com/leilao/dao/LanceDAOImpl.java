package com.leilao.dao;

import com.leilao.db.ConexaoBD;
import com.leilao.model.Lance;
import java.sql.*;

public class LanceDAOImpl implements ILanceDAO {
    @Override
    public void salvar(Lance lance, int leilaoId) throws SQLException {
        String sql = "INSERT INTO lance (leilao_id, comprador_id, valor, data_hora) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, leilaoId);
            ps.setInt(2, lance.getComprador().getId());
            ps.setBigDecimal(3, lance.getValor());
            ps.setTimestamp(4, Timestamp.valueOf(lance.getDataHora()));

            ps.executeUpdate();
        }
    }
}