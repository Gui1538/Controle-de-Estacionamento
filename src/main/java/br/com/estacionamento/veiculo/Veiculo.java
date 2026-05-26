package br.com.estacionamento.veiculo;

import br.com.estacionamento.cliente.Cliente;

public class Veiculo {
    private String placa;
    private String marca;
    private String modelo;
    private String tipo;
    private Cliente cliente; // composição: Veiculo "tem um" Cliente

    /**
     * Construtor principal — recebe um Cliente já existente.
     * O CPF é obtido via composição (cliente.getCpf()), sem variável duplicada.
     */
    public Veiculo(String placa, String marca, String modelo, String tipo, Cliente cliente) {
        this.placa   = placa;
        this.marca   = marca;
        this.modelo  = modelo;
        this.tipo    = tipo;
        this.cliente = cliente;
    }

    public String getPlaca()      { return placa; }
    public String getMarca()      { return marca; }
    public String getModelo()     { return modelo; }
    public String getTipo()       { return tipo; }
    public Cliente getCliente()   { return cliente; }

    /** Atalho de composição — evita expor o Cliente só para pegar o CPF */
    public String getCpfCliente() { return cliente.getCpf(); }
}
