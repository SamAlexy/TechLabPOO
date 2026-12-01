package com.techlab.model;

import java.time.LocalDate;

public class ChamadoSuporte {

    private String id;
    private String titulo;
    private String descricao;
    private String prioridade;
    private LocalDate dataAbertura;
    private AtivoTI ativoRelacionado;

    public ChamadoSuporte(String id, String titulo, String descricao, String prioridade,
                          LocalDate dataAbertura, AtivoTI ativoRelacionado) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.dataAbertura = dataAbertura;
        this.ativoRelacionado = ativoRelacionado;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public LocalDate getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(LocalDate dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public AtivoTI getAtivoRelacionado() {
        return ativoRelacionado;
    }

    public void setAtivoRelacionado(AtivoTI ativoRelacionado) {
        this.ativoRelacionado = ativoRelacionado;
    }

    @Override
    public String toString() {
        return "ChamadoSuporte{" +
                "id='" + id + '\'' +
                ", titulo='" + titulo + '\'' +
                ", descricao='" + descricao + '\'' +
                ", prioridade='" + prioridade + '\'' +
                ", dataAbertura=" + dataAbertura +
                ", ativoRelacionado=" + ativoRelacionado +
                '}';
    }
}
