package br.com.estacionamento.estacionamento;

import java.time.LocalDateTime;

public class Estacionamento {
    private int vaga;
    private String placa;
    private LocalDateTime entrada;

    public Estacionamento(int vaga, String placa) {
        this.vaga = vaga;
        this.placa = placa;
        this.entrada = LocalDateTime.now();
    }

    public int getVaga(){
        return vaga;
    }
    public String getPlaca() {
        return placa;
    }
    public LocalDateTime getEntrada() {
        return entrada;
    }
}