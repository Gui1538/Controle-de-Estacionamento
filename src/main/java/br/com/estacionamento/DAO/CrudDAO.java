package br.com.estacionamento.DAO;

import java.util.List;

public interface CrudDAO<T, ID> {
    void salvar(T obj);

    T buscarPorID(ID id);



    boolean atualizar(T obj);

    void deletar(ID id);
}