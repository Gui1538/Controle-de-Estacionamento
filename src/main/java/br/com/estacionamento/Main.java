package br.com.estacionamento;


import static br.com.estacionamento.menu.Menu.*;

public class Main {

    public static void main(String[] args) {


        int op;
        do {
            exibirMenu();
            op = lerOpcao();
            processarOpcao(op);
        } while (op != 0);
    }
}