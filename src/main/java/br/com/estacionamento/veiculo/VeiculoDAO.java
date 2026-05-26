package br.com.estacionamento.veiculo;

import br.com.estacionamento.cliente.Cliente;
import br.com.estacionamento.dao.BaseDAO;
import br.com.estacionamento.dao.DAO;

public class VeiculoDAO extends BaseDAO implements DAO<Veiculo> {

    @Override
    public void salvar(Veiculo v) {
        String sql = "INSERT INTO Veiculo (placa, marca, modelo, tipo, cpf_cliente) VALUES (?, ?, ?, ?, ?)";
        executar(sql, stmt -> {
            stmt.setString(1, v.getPlaca());
            stmt.setString(2, v.getMarca());
            stmt.setString(3, v.getModelo());
            stmt.setString(4, v.getTipo());
            stmt.setString(5, v.getCpfCliente());
        });
    }

    @Override
    public Veiculo buscar(String placa) {
        String sql = """
                SELECT v.placa, v.marca, v.modelo, v.tipo, c.cpf, c.nome
                FROM Veiculo v
                JOIN Cliente c ON v.cpf_cliente = c.cpf
                WHERE v.placa = ?
                """;
        return consultar(sql,
                stmt -> stmt.setString(1, placa),
                rs   -> new Veiculo(
                        rs.getString("placa"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("tipo"),
                        new Cliente(rs.getString("cpf"), rs.getString("nome"))
                )
        );
    }

    public boolean atualizar(String placa, String marca, String modelo) {
        String sql = "UPDATE Veiculo SET marca = ?, modelo = ? WHERE placa = ?";
        return executar(sql, stmt -> {
            stmt.setString(1, marca);
            stmt.setString(2, modelo);
            stmt.setString(3, placa);
        });
    }
}
