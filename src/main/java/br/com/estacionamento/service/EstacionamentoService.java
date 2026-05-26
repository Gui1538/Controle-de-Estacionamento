package br.com.estacionamento.service;

import br.com.estacionamento.cliente.Cliente;
import br.com.estacionamento.cliente.ClienteDAO;
import br.com.estacionamento.estacionamento.Estacionamento;
import br.com.estacionamento.estacionamento.EstacionamentoDAO;
import br.com.estacionamento.veiculo.Veiculo;
import br.com.estacionamento.veiculo.VeiculoDAO;

import java.util.List;

public class EstacionamentoService {

    private final ClienteDAO      clienteDAO      = new ClienteDAO();
    private final VeiculoDAO      veiculoDAO      = new VeiculoDAO();
    private final EstacionamentoDAO estacionamentoDAO = new EstacionamentoDAO();

    /**
     * Adiciona um veículo ao estacionamento.
     * Se o cliente já existir no banco, reutiliza o cadastro existente.
     * O Veiculo recebe o objeto Cliente por composição — sem duplicar o CPF.
     */
    public boolean adicionar(String nome, String cpf, String placa,
                             String marca, String modelo, String tipo, int vaga) {
        try {
            // Busca ou cria o cliente
            Cliente cliente = clienteDAO.buscar(cpf);
            if (cliente == null) {
                cliente = new Cliente(cpf, nome);
                clienteDAO.salvar(cliente);
            }

            // Veiculo recebe o Cliente diretamente — composição correta
            veiculoDAO.salvar(new Veiculo(placa, marca, modelo, tipo, cliente));
            estacionamentoDAO.salvar(new Estacionamento(vaga, placa));
            return true;

        } catch (Exception e) {
            System.out.println("Erro ao adicionar veículo: " + e.getMessage());
            return false;
        }
    }

    public boolean realocarVeiculo(String placa, int novaVaga) {
        if (estacionamentoDAO.vagaOcupada(novaVaga)) return false;
        return estacionamentoDAO.atualizarVaga(placa, novaVaga);
    }

    public boolean existeCliente(String cpf) {
        return clienteDAO.existePorCpf(cpf);
    }

    public boolean vagaOcupada(int vaga) {
        return estacionamentoDAO.vagaOcupada(vaga);
    }

    public List<Integer> vagasOcupadas() {
        return estacionamentoDAO.vagasOcupadas();
    }

    public String buscarDadosVeiculo(String cpf, String placa) {
        return clienteDAO.buscarDadosCompletos(cpf, placa);
    }

    public boolean remover(String cpf) {
        if (!clienteDAO.existePorCpf(cpf)) return false;
        clienteDAO.deletar(cpf);
        return true;
    }

    public void exibirVagas() {
        estacionamentoDAO.listarCompleto();
    }
}
