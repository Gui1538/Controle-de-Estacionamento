package br.com.estacionamento.estacionamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import br.com.estacionamento.DAO.BaseDAO;
import br.com.estacionamento.util.Conexao;

public class EstacionamentoDAO extends BaseDAO {

    public void salvar(Estacionamento e) {
        String sql = "INSERT INTO Estacionamento (vaga, placa, data_entrada) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, e.getVaga());
            stmt.setString(2, e.getPlaca());
            stmt.setTimestamp(3, Timestamp.valueOf(e.getEntrada()));

            stmt.executeUpdate();

        } catch (SQLException ex) {
            System.out.println("Erro ao salvar estacionamento");
        }
    }

    public void listarCompleto() {

        String sql = """
            SELECT c.nome, v.placa, v.modelo, e.vaga
            FROM Cliente c
            JOIN Veiculo v ON c.cpf = v.cpf_cliente
            JOIN Estacionamento e ON v.placa = e.placa
        """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                System.out.println();
                System.out.println(
                    "Cliente: " + rs.getString("nome") +
                    " | Placa: " + rs.getString("placa") +
                    " | Modelo: " + rs.getString("modelo") +
                    " | Vaga: " + rs.getInt("vaga")
                );
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar");
        }
    }

    public List<Integer> vagasOcupadas(){
        String sql = "SELECT Vaga FROM Estacionamento";
        List<Integer> ocupadas = new ArrayList<>();

        try(Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()){

            while(rs.next()) {
                ocupadas.add(rs.getInt("vaga"));
            }
        }catch(SQLException e){
            System.out.println("ERRO: vagas ocupadas");
        }
        return ocupadas;
    }

    public boolean vagaOcupada(int vaga){
        String sql = "SELECT 1 FROM Estacionamento WHERE Vaga = ? ";
        try(Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setInt(1, vaga);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch(SQLException e){
            System.out.println("ERRO ao encontrar vaga!");
            return true;
        }
    }

    public boolean atualizarVaga(String placa, int vaga){
        String sql = "UPDATE Estacionamento SET vaga = ? WHERE placa = ?";

        try(Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setInt(1, vaga);
            stmt.setString(2, placa);
            return stmt.executeUpdate() > 0;
        }catch(SQLException e){
            System.out.println("ERRO ao atualizar vaga!");
            return false;
        }
    }

}