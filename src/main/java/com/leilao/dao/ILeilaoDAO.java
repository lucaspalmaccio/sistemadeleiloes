package com.leilao.dao;

import com.leilao.model.Leilao;
import java.sql.SQLException;
import java.util.List;

public interface ILeilaoDAO {
    // CREATE
    void salvar(Leilao leilao) throws SQLException;

    // READ
    List<Leilao> buscarAbertos() throws SQLException;
    Leilao buscarPorId(int id) throws SQLException;
    List<Leilao> buscarTodos() throws SQLException;

    // UPDATE
    void atualizar(Leilao leilao) throws SQLException;

    // DELETE
    void deletar(int id) throws SQLException;
}