package com.leilao.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBD {
    // MANTENDO 'postgres' PORQUE SUAS TABELAS ESTÃO LÁ
    // Se quiser mudar para 'leilao_db', certifique-se de criar as tabelas nele antes!
    private static final String URL = "jdbc:postgresql://localhost:5432/postgres";

    private static final String USER = "postgres";
    private static final String PASS = "Andressa@55"; // <--- SENHA ATUALIZADA

    public static Connection getConexao() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC não encontrado! Verifique o pom.xml.", e);
        }
    }
}