package com.techlab.model;

import java.time.LocalDate;

public class DispositivoRede extends AtivoTI {

    private String enderecoIp;
    private String macAddress;

    public DispositivoRede(String id, String codigoPatrimonio, String modelo, LocalDate dataAquisicao, String status,
                           String enderecoIp, String macAddress) {
        super(id, codigoPatrimonio, modelo, dataAquisicao, status);
        this.enderecoIp = enderecoIp;
        this.macAddress = macAddress;
    }

    public String getEnderecoIp() {
        return enderecoIp;
    }

    public void setEnderecoIp(String enderecoIp) {
        this.enderecoIp = enderecoIp;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    @Override
    public String getTipo() {
        return "DispositivoRede";
    }

    @Override
    public String toString() {
        return "DispositivoRede{" +
                "enderecoIp='" + enderecoIp + '\'' +
                ", macAddress='" + macAddress + '\'' +
                ", " + super.toString() +
                '}';
    }
}
