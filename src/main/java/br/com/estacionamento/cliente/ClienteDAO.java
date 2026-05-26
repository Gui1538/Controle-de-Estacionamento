package br.com.estacionamento.cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import br.com.estacionamento.DAO.BaseDAO;
import br.com.estacionamento.DAO.CrudDAO;

public class ClienteDAO extends BaseDAO implements CrudDAO<Cliente, String> {

    @Override
    public void salvar(Cliente c) {
        String sql = "INSERT INTO Cliente (cpf, nome) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getCpf());
            stmt.setString(2, c.getNome());
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao salvar cliente: " + e.getMessage());
        }
    }

    public Cliente buscarPorID(String cpf) {
        String sql = "SELECT * FROM Cliente WHERE cpf = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Cliente(rs.getString("cpf"), rs.getString("nome"));
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar cliente");
        }
        return null;
    }

    public String buscarDadosCompletos(String cpf, String placa) {
        String sql = """
                SELECT c.nome, v.placa, v.marca, v.modelo, e.vaga
                FROM Cliente c
                JOIN Veiculo v ON c.cpf = v.cpf_cliente
                JOIN Estacionamento e ON v.placa = e.placa
                WHERE c.cpf = ? AND v.placa = ?
                """;
        try(Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setString(1, cpf);
            stmt.setString(2, placa);
            ResultSet rs = stmt.executeQuery();

            if(rs.next()){
                return String.format(
                        "\nNome: %s\tPlaca: %s\tMarca: %s\tModelo: %s\tVaga Atual: %d\t",
                                rs.getString("nome"),
                                rs.getString("placa"),
                                rs.getString("marca"),
                                rs.getString("modelo"),
                                rs.getInt("vaga")

                );
            }
        }catch(SQLException e){
            System.out.println("ERRO ao buscar dados");
        }
        return null;
    }

    public boolean existePorCpf(String cpf){
        String sql = "SELECT 1 FROM Cliente WHERE cpf=?";

        try(Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setString(1, cpf);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e){
            System.out.println("ERRO ao buscar cliente");
            return false;
        }
    }

    public boolean atualizar(Cliente c) {
        String sql = "UPDATE Cliente SET nome=? WHERE cpf=?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNome());
            stmt.setString(2, c.getCpf());
            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar cliente");
            return false;
        }
    }

    public void deletar(String cpf) {
        String sql = "DELETE FROM Cliente WHERE cpf=?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao deletar cliente");
        }
    }
}
