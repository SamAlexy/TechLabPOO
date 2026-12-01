package com.techlab.model;

import java.time.LocalDate;

public class Servidor extends AtivoTI {

    private int quantidadeRamGB;
    private String sistemaOperacional;

    public Servidor(String id, String codigoPatrimonio, String modelo, LocalDate dataAquisicao, String status,
                    int quantidadeRamGB, String sistemaOperacional) {
        super(id, codigoPatrimonio, modelo, dataAquisicao, status);
        this.quantidadeRamGB = quantidadeRamGB;
        this.sistemaOperacional = sistemaOperacional;
    }

    public int getQuantidadeRamGB() {
        return quantidadeRamGB;
    }

    public void setQuantidadeRamGB(int quantidadeRamGB) {
        this.quantidadeRamGB = quantidadeRamGB;
    }

    public String getSistemaOperacional() {
        return sistemaOperacional;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = sistemaOperacional;
    }

    @Override
    public String getTipo() {
        return "Servidor";
    }

    @Override
    public String toString() {
        return "Servidor{" +
                "quantidadeRamGB=" + quantidadeRamGB +
                ", sistemaOperacional='" + sistemaOperacional + '\'' +
                ", " + super.toString() +
                '}';
    }
}
