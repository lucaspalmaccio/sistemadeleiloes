package com.leilao.dao;

import com.leilao.db.ConexaoBD;
import com.leilao.model.Item;
import java.sql.*;

public class ItemDAOImpl {

    public void salvar(Item item) throws SQLException {
        String sql = "INSERT INTO item (nome, descricao, vendedor_id) VALUES (?, ?, ?)";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, item.getNome());
            ps.setString(2, item.getDescricao());
            // Para o MVP, fixamos o vendedor ID 1 (Loja do Zé) ou deixamos NULL se não tiver login de vendedor
            ps.setInt(3, 1);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setId(rs.getInt(1)); // Preenche o ID gerado no objeto
                }
            }
        }
    }
}