package com.techlab.interfaces;

import java.util.List;

public interface IPersistencia<T> {

    void salvar(T entidade) throws Exception;

    List<T> listar() throws Exception;

    void atualizar(T entidade) throws Exception;

    void excluir(String id) throws Exception;
}
