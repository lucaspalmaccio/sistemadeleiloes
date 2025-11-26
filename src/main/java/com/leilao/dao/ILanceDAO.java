package com.leilao.dao;
import com.leilao.model.Lance;
import java.sql.SQLException;

public interface ILanceDAO {
    void salvar(Lance lance, int leilaoId) throws SQLException;
}