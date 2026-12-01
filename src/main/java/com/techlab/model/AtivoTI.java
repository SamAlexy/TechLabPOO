package com.techlab.model;

import java.time.LocalDate;

public abstract class AtivoTI {

    private String id;
    private String codigoPatrimonio;
    private String modelo;
    private LocalDate dataAquisicao;
    private String status;

    public AtivoTI(String id, String codigoPatrimonio, String modelo, LocalDate dataAquisicao, String status) {
        this.id = id;
        this.codigoPatrimonio = codigoPatrimonio;
        this.modelo = modelo;
        this.dataAquisicao = dataAquisicao;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public void setCodigoPatrimonio(String codigoPatrimonio) {
        this.codigoPatrimonio = codigoPatrimonio;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public LocalDate getDataAquisicao() {
        return dataAquisicao;
    }

    public void setDataAquisicao(LocalDate dataAquisicao) {
        this.dataAquisicao = dataAquisicao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public abstract String getTipo();

    @Override
    public String toString() {
        return "AtivoTI{" +
                "id='" + id + '\'' +
                ", codigoPatrimonio='" + codigoPatrimonio + '\'' +
                ", modelo='" + modelo + '\'' +
                ", dataAquisicao=" + dataAquisicao +
                ", status='" + status + '\'' +
                '}';
    }
}
