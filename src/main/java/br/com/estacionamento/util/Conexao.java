package br.com.estacionamento.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexao {
    private static final String URL      = "jdbc:mysql://localhost:3306/estacionamento?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER     = "developer";
    private static final String PASSWORD = "153826";

    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            throw new RuntimeException("Erro na conexão: " + e.getMessage());
        }
    }
}
