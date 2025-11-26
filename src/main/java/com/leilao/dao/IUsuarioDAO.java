package com.leilao.dao;

import com.leilao.model.Usuario;
import java.sql.SQLException;
import java.util.List;

public interface IUsuarioDAO {
    // CREATE
    void salvar(Usuario usuario) throws SQLException;

    // READ
    Usuario buscarPorId(int id) throws SQLException;
    Usuario buscarPorEmail(String email) throws SQLException;
    List<Usuario> buscarTodos() throws SQLException;

    // UPDATE
    void atualizar(Usuario usuario) throws SQLException;

    // DELETE
    void deletar(int id) throws SQLException;
}