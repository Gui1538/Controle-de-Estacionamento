package br.com.estacionamento.cliente;

import br.com.estacionamento.dao.BaseDAO;
import br.com.estacionamento.dao.DAO;

public class ClienteDAO extends BaseDAO implements DAO<Cliente> {

    @Override
    public void salvar(Cliente c) {
        String sql = "INSERT INTO Cliente (cpf, nome) VALUES (?, ?)";
        executar(sql, stmt -> {
            stmt.setString(1, c.getCpf());
            stmt.setString(2, c.getNome());
        });
    }

    @Override
    public Cliente buscar(String cpf) {
        String sql = "SELECT * FROM Cliente WHERE cpf = ?";
        return consultar(sql,
                stmt -> stmt.setString(1, cpf),
                rs   -> new Cliente(rs.getString("cpf"), rs.getString("nome"))
        );
    }

    public boolean existePorCpf(String cpf) {
        String sql = "SELECT 1 FROM Cliente WHERE cpf = ?";
        return existe(sql, stmt -> stmt.setString(1, cpf));
    }

    public boolean atualizar(String cpf, String nome) {
        String sql = "UPDATE Cliente SET nome = ? WHERE cpf = ?";
        return executar(sql, stmt -> {
            stmt.setString(1, nome);
            stmt.setString(2, cpf);
        });
    }

    public void deletar(String cpf) {
        String sql = "DELETE FROM Cliente WHERE cpf = ?";
        executar(sql, stmt -> stmt.setString(1, cpf));
    }

    public String buscarDadosCompletos(String cpf, String placa) {
        String sql = """
                SELECT c.nome, v.placa, v.marca, v.modelo, e.vaga
                FROM Cliente c
                JOIN Veiculo v ON c.cpf = v.cpf_cliente
                JOIN Estacionamento e ON v.placa = e.placa
                WHERE c.cpf = ? AND v.placa = ?
                """;

        return consultar(sql,
                stmt -> {
                    stmt.setString(1, cpf);
                    stmt.setString(2, placa);
                },
                rs -> String.format(
                        "\nNome: %s\tPlaca: %s\tMarca: %s\tModelo: %s\tVaga Atual: %d",
                        rs.getString("nome"),
                        rs.getString("placa"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("vaga")
                )
        );
    }
}
