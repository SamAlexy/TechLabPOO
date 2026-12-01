package com.techlab.interfaces;

public interface IConexaoBD {

    boolean conectar();

    void desconectar();

    boolean estaConectado();
}
