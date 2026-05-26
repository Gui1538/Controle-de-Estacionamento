package br.com.estacionamento.veiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import br.com.estacionamento.DAO.BaseDAO;

public class VeiculoDAO extends BaseDAO {

    public void salvar(Veiculo v) {
        String sql = "INSERT INTO Veiculo (placa, marca, modelo, tipo, cpf) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, v.getPlaca());
            stmt.setString(2, v.getMarca());
            stmt.setString(3, v.getModelo());
            stmt.setString(4, v.getTipo());
            stmt.setString(5, v.getCpfCliente());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao salvar veículo: " + e.getMessage());
        }
    }

    public boolean atualizar(String placa, String marca, String modelo) {
        String sql = "UPDATE Veiculo SET marca=?, modelo=? WHERE placa=?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, marca);
            stmt.setString(2, modelo);
            stmt.setString(3, placa);
            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar veículo");
            return false;
        }
    }
}