package com.techlab.model;

import java.time.LocalDate;

public class EstacaoTrabalho extends AtivoTI {

    private String processador;
    private int memoriaGB;

    public EstacaoTrabalho(String id, String codigoPatrimonio, String modelo, LocalDate dataAquisicao, String status,
                           String processador, int memoriaGB) {
        super(id, codigoPatrimonio, modelo, dataAquisicao, status);
        this.processador = processador;
        this.memoriaGB = memoriaGB;
    }

    public String getProcessador() {
        return processador;
    }

    public void setProcessador(String processador) {
        this.processador = processador;
    }

    public int getMemoriaGB() {
        return memoriaGB;
    }

    public void setMemoriaGB(int memoriaGB) {
        this.memoriaGB = memoriaGB;
    }

    @Override
    public String getTipo() {
        return "EstacaoTrabalho";
    }

    @Override
    public String toString() {
        return "EstacaoTrabalho{" +
                "processador='" + processador + '\'' +
                ", memoriaGB=" + memoriaGB +
                ", " + super.toString() +
                '}';
    }
}
