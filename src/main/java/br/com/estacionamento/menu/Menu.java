package br.com.estacionamento.menu;


import br.com.estacionamento.service.EstacionamentoService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Menu {

    private static final Scanner sc = new Scanner(System.in);
    private static final EstacionamentoService service = new EstacionamentoService();

    public static void exibirMenu() {
        System.out.println("""
                
                ========= SISTEMA DE ESTACIONAMENTO =========
                 1  Adicionar veículo
                 2  Listar veículos
                 3  Realocar veiculo
                 4  Remover veículo
                 0  Sair
                ==============================================""");
        System.out.print("Escolha uma opção: ");
    }


    public static int lerOpcao() {
        int op = sc.nextInt();
        sc.nextLine();
        return op;
    }

    public static void processarOpcao(int op) {
        switch (op) {
            case 1 -> adicionarVeiculo();
            case 2 -> service.exibirVagas();
            case 3 -> editarVeiculo();
            case 4 -> removerVeiculo();
            case 0 -> System.out.println("Saindo...");
            default -> System.out.println("\nOpção inválida!");
        }
    }

    public static void adicionarVeiculo() {
        System.out.print("Nome do proprietário: ");
        String nome = sc.nextLine();
        System.out.print("CPF: ");
        String cpf = sc.nextLine();
        System.out.print("Placa: ");
        String placa = sc.nextLine();
        System.out.print("Marca: ");
        String marca = sc.nextLine();
        System.out.print("Modelo: ");
        String modelo = sc.nextLine();
        System.out.print("Tipo: ");
        String tipo = sc.nextLine();
        System.out.print("Vaga: ");
        int vaga = sc.nextInt();
        sc.nextLine();

        service.adicionar(nome, cpf, placa, marca, modelo, tipo, vaga);
    }

    private static void editarVeiculo() {

        final int TOTAL_VAGAS = 50;

        System.out.print("CPF do proprietário: ");
        String cpf = sc.nextLine();

        if(!service.existeCliente(cpf)){
            System.out.println("ERRO: CPF nao encontrado");
            return;
        }

        System.out.print("Placa: ");
        String placa = sc.nextLine();

        String dados = service.buscarDadosVeiculo(cpf, placa);
        if(dados == null){
            System.out.println("ERRO: Veiculo nao encontrado para este CPF e placa.");
            return;
        }

        System.out.println("\n========== DADOS ATUAIS ==========");
        System.out.println(dados);

        exibirVagas(TOTAL_VAGAS);

        while (true) {
            System.out.print("\nDigite o numero da nova vaga: ");
            int novaVaga;
            try {
                novaVaga = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("ERRO: Digite um numero valido!");
                continue;
            }

            if (novaVaga < 1 || novaVaga > TOTAL_VAGAS) {
                System.out.println("ERRO: Vaga invalida. Escolha entre 1 e " + TOTAL_VAGAS + ".");
                exibirVagas(TOTAL_VAGAS);
                continue;
            }

            if (service.vagaOcupada(novaVaga)) {
                System.out.println("ERRO: Vaga " + novaVaga + " ja esta ocupada.");
                exibirVagas(TOTAL_VAGAS);
                continue;
            }

            if (service.realocarVeiculo(placa, novaVaga)) {
                System.out.println("\nVeiculo realocado com sucesso para a vaga " + novaVaga + "!");
                break;
            } else {
                System.out.println("ERRO: Nao foi possivel realocar o veiculo.");
                break;
            }
        }

    }

    private static void exibirVagas(int total){
        List<Integer> ocupadas = service.vagasOcupadas();
        List<Integer> livres = new ArrayList<>();

        for(int i = 1; i <= total; i++){
            if(!ocupadas.contains(i)) livres.add(i);
        }

        System.out.println("======== VAGAS ========");
        System.out.println("Total:    " + total);
        System.out.println("Ocupadas: " + ocupadas.size() + " -> " + ocupadas);
        System.out.println("Livres:   " + livres.size() + " -> " + livres);
        System.out.println("========================");
    }

    private static void removerVeiculo() {
        System.out.print("CPF do proprietário: ");
        String cpf = sc.nextLine();

        if(service.remover(cpf)){
            System.out.println("Veiculo removido com sucesso!");
        }else{
            System.out.println("ERRO: CPF nao encontrado.");
        }
    }




}
