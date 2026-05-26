package br.com.estacionamento.dao;

/**
 * Contrato base para todos os DAOs.
 * Todo DAO deve ser capaz de salvar e buscar por uma chave String.
 */
public interface DAO<T> {
    void salvar(T obj);
    T buscar(String chave);
}
