package br.com.estacionamento.DAO;

import br.com.estacionamento.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public abstract class BaseDAO{
    protected Connection getConnection() throws SQLException {
        return Conexao.conectar();
    }

    protected void fecharStatement(PreparedStatement stmt){
        try {
            if(stmt != null){
                stmt.close();
            }
        }catch (SQLException e){
            System.out.println("Erro ao fechar statement: " + e.getMessage());
        }
    }
}
