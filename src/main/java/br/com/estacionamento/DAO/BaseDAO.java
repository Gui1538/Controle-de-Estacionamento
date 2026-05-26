package br.com.estacionamento.dao;

import br.com.estacionamento.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Classe base abstrata para todos os DAOs.
 *
 * Centraliza a infraestrutura de conexão e execução de queries,
 * eliminando a repetição de blocos try/catch/Connection em cada DAO filho.
 *
 * Os DAOs filhos herdam os métodos protegidos e só precisam
 * fornecer o SQL e a lógica de mapeamento específica.
 */
public abstract class BaseDAO {

    /**
     * Executa um INSERT, UPDATE ou DELETE.
     * Retorna true se ao menos uma linha foi afetada.
     */
    protected boolean executar(String sql, ConfiguradorStmt configurador) {
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            configurador.configurar(stmt);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao executar operação: " + e.getMessage());
            return false;
        }
    }

    /**
     * Executa um SELECT e aplica um mapeador no ResultSet.
     * Retorna o objeto mapeado, ou null se não encontrado.
     */
    protected <T> T consultar(String sql, ConfiguradorStmt configurador, MapeadorResultSet<T> mapeador) {
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            configurador.configurar(stmt);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapeador.mapear(rs);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao consultar: " + e.getMessage());
        }
        return null;
    }

    /**
     * Executa um SELECT sem parâmetros e aplica um mapeador em cada linha,
     * acumulando os resultados numa lista.
     */
    protected <T> java.util.List<T> consultarLista(String sql, MapeadorResultSet<T> mapeador) {
        return consultarListaComParam(sql, stmt -> {}, mapeador);
    }

    /**
     * Executa um SELECT com parâmetros e acumula os resultados numa lista.
     */
    protected <T> java.util.List<T> consultarListaComParam(String sql, ConfiguradorStmt configurador, MapeadorResultSet<T> mapeador) {
        java.util.List<T> lista = new java.util.ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            configurador.configurar(stmt);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lista.add(mapeador.mapear(rs));
            }

        } catch (SQLException e) {
            System.out.println("Erro ao consultar lista: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Verifica se existe um registro com base num SELECT retornando boolean.
     */
    protected boolean existe(String sql, ConfiguradorStmt configurador) {
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            configurador.configurar(stmt);
            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.out.println("Erro ao verificar existência: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Interfaces funcionais internas — permitem passar lambdas nos métodos acima
    // -------------------------------------------------------------------------

    @FunctionalInterface
    protected interface ConfiguradorStmt {
        void configurar(PreparedStatement stmt) throws SQLException;
    }

    @FunctionalInterface
    protected interface MapeadorResultSet<T> {
        T mapear(ResultSet rs) throws SQLException;
    }
}
