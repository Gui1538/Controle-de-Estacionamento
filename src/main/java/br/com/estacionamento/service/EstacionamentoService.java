package br.com.estacionamento.service;

import br.com.estacionamento.DAO.BaseDAO;
import br.com.estacionamento.DAO.CrudDAO;
import br.com.estacionamento.cliente.Cliente;
import br.com.estacionamento.cliente.ClienteDAO;
import br.com.estacionamento.estacionamento.Estacionamento;
import br.com.estacionamento.estacionamento.EstacionamentoDAO;
import br.com.estacionamento.veiculo.Veiculo;
import br.com.estacionamento.veiculo.VeiculoDAO;

import java.util.List;


public class EstacionamentoService extends BaseDAO {

    private ClienteDAO clienteDAO = new ClienteDAO();
    private VeiculoDAO veiculoDAO = new VeiculoDAO();
    private EstacionamentoDAO estacionamentoDAO = new EstacionamentoDAO();

    public boolean adicionar(String nome, String cpf, String placa, String marca, String modelo, String tipo, int vaga) {

        try {
            Cliente cliente = clienteDAO.buscarPorID(cpf);
            if(cliente == null){
                cliente = new Cliente(cpf, nome);
                clienteDAO.salvar(cliente);
            }
            veiculoDAO.salvar(new Veiculo(placa, marca, modelo, tipo, cliente));
            estacionamentoDAO.salvar(new Estacionamento(vaga, placa));
            return true;
        } catch (Exception e){
            return false;
        }

    }


    public boolean realocarVeiculo(String placa, int novaVaga) {
        if(estacionamentoDAO.vagaOcupada(novaVaga)){
            return false;
        }
        return estacionamentoDAO.atualizarVaga(placa, novaVaga);
    }

    public boolean existeCliente(String cpf){
        return clienteDAO.existePorCpf(cpf);
    }

    public boolean vagaOcupada(int vaga){
        return estacionamentoDAO.vagaOcupada(vaga);
    }

    public List<Integer> vagasOcupadas(){
        return estacionamentoDAO.vagasOcupadas();
    }

    public String buscarDadosVeiculo(String cpf, String plca){
        return clienteDAO.buscarDadosCompletos(cpf, plca);
    }


    public boolean remover(String cpf) {
        if(!clienteDAO.existePorCpf(cpf)){
            return false;
        }

        clienteDAO.deletar(cpf);
        return true;
    }

    public void exibirVagas() {
        estacionamentoDAO.listarCompleto();
    }


}