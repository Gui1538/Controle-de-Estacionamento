package br.com.estacionamento.menu;

import br.com.estacionamento.service.EstacionamentoService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Menu {

    private static final int TOTAL_VAGAS = 50;
    private static final Scanner sc      = new Scanner(System.in);
    private static final EstacionamentoService service = new EstacionamentoService();

    public static void exibirMenu() {
        System.out.println("""
                
                ========= SISTEMA DE ESTACIONAMENTO =========
                 1  Adicionar veículo
                 2  Listar veículos
                 3  Realocar veículo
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

    private static void adicionarVeiculo() {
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

        exibirVagas(TOTAL_VAGAS);
        System.out.print("Vaga: ");
        int vaga = sc.nextInt();
        sc.nextLine();

        if (service.adicionar(nome, cpf, placa, marca, modelo, tipo, vaga)) {
            System.out.println("Veículo adicionado com sucesso!");
        } else {
            System.out.println("ERRO: Não foi possível adicionar o veículo.");
        }
    }

    private static void editarVeiculo() {
        System.out.print("CPF do proprietário: ");
        String cpf = sc.nextLine();

        if (!service.existeCliente(cpf)) {
            System.out.println("ERRO: CPF não encontrado.");
            return;
        }

        System.out.print("Placa: ");
        String placa = sc.nextLine();

        String dados = service.buscarDadosVeiculo(cpf, placa);
        if (dados == null) {
            System.out.println("ERRO: Veículo não encontrado para este CPF e placa.");
            return;
        }

        System.out.println("\n========== DADOS ATUAIS ==========");
        System.out.println(dados);

        exibirVagas(TOTAL_VAGAS);

        while (true) {
            System.out.print("\nDigite o número da nova vaga: ");
            int novaVaga;
            try {
                novaVaga = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("ERRO: Digite um número válido!");
                continue;
            }

            if (novaVaga < 1 || novaVaga > TOTAL_VAGAS) {
                System.out.println("ERRO: Vaga inválida. Escolha entre 1 e " + TOTAL_VAGAS + ".");
                continue;
            }

            if (service.vagaOcupada(novaVaga)) {
                System.out.println("ERRO: Vaga " + novaVaga + " já está ocupada.");
                continue;
            }

            if (service.realocarVeiculo(placa, novaVaga)) {
                System.out.println("\nVeículo realocado com sucesso para a vaga " + novaVaga + "!");
            } else {
                System.out.println("ERRO: Não foi possível realocar o veículo.");
            }
            break;
        }
    }

    private static void exibirVagas(int total) {
        List<Integer> ocupadas = service.vagasOcupadas();
        List<Integer> livres   = new ArrayList<>();

        for (int i = 1; i <= total; i++) {
            if (!ocupadas.contains(i)) livres.add(i);
        }

        System.out.println("======== VAGAS ========");
        System.out.println("Total:    " + total);
        System.out.println("Ocupadas: " + ocupadas.size() + " -> " + ocupadas);
        System.out.println("Livres:   " + livres.size()   + " -> " + livres);
        System.out.println("========================");
    }

    private static void removerVeiculo() {
        System.out.print("CPF do proprietário: ");
        String cpf = sc.nextLine();

        if (service.remover(cpf)) {
            System.out.println("Veículo removido com sucesso!");
        } else {
            System.out.println("ERRO: CPF não encontrado.");
        }
    }
}
