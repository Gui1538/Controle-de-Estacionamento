package br.com.estacionamento.estacionamento;

import br.com.estacionamento.dao.BaseDAO;
import br.com.estacionamento.dao.DAO;

import java.sql.Timestamp;
import java.util.List;

public class EstacionamentoDAO extends BaseDAO implements DAO<Estacionamento> {

    @Override
    public void salvar(Estacionamento e) {
        String sql = "INSERT INTO Estacionamento (vaga, placa, data_entrada) VALUES (?, ?, ?)";
        executar(sql, stmt -> {
            stmt.setInt(1, e.getVaga());
            stmt.setString(2, e.getPlaca());
            stmt.setTimestamp(3, Timestamp.valueOf(e.getEntrada()));
        });
    }

    @Override
    public Estacionamento buscar(String placa) {
        String sql = "SELECT * FROM Estacionamento WHERE placa = ?";
        return consultar(sql,
                stmt -> stmt.setString(1, placa),
                rs   -> new Estacionamento(rs.getInt("vaga"), rs.getString("placa"))
        );
    }

    public List<Integer> vagasOcupadas() {
        String sql = "SELECT vaga FROM Estacionamento";
        return consultarLista(sql, rs -> rs.getInt("vaga"));
    }

    public boolean vagaOcupada(int vaga) {
        String sql = "SELECT 1 FROM Estacionamento WHERE vaga = ?";
        return existe(sql, stmt -> stmt.setInt(1, vaga));
    }

    public boolean atualizarVaga(String placa, int novaVaga) {
        String sql = "UPDATE Estacionamento SET vaga = ? WHERE placa = ?";
        return executar(sql, stmt -> {
            stmt.setInt(1, novaVaga);
            stmt.setString(2, placa);
        });
    }

    public void listarCompleto() {
        String sql = """
                SELECT c.nome, v.placa, v.modelo, e.vaga
                FROM Cliente c
                JOIN Veiculo v ON c.cpf = v.cpf_cliente
                JOIN Estacionamento e ON v.placa = e.placa
                ORDER BY e.vaga
                """;

        List<String> linhas = consultarLista(sql, rs -> String.format(
                "Vaga: %-3d | Cliente: %-20s | Placa: %-8s | Modelo: %s",
                rs.getInt("vaga"),
                rs.getString("nome"),
                rs.getString("placa"),
                rs.getString("modelo")
        ));

        if (linhas.isEmpty()) {
            System.out.println("Nenhum veículo estacionado.");
            return;
        }
        linhas.forEach(System.out::println);
    }
}
