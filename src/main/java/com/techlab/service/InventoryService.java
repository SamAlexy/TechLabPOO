package com.techlab.service;

import com.techlab.interfaces.INotificavel;
import com.techlab.model.AtivoTI;
import com.techlab.model.ChamadoSuporte;
import com.techlab.repository.AtivoRepository;
import com.techlab.repository.ChamadoRepository;

import java.util.List;

/**
 * Serviço de inventário: cadastro de ativos, abertura de chamados e resumo.
 */
public class InventoryService implements INotificavel {

    private final AtivoRepository ativoRepository;
    private final ChamadoRepository chamadoRepository;

    public InventoryService(AtivoRepository ativoRepository, ChamadoRepository chamadoRepository) {
        this.ativoRepository = ativoRepository;
        this.chamadoRepository = chamadoRepository;
    }

    public void cadastrarAtivo(AtivoTI ativo) {
        try {
            ativoRepository.salvar(ativo);
            notificar("Ativo cadastrado: " + ativo.getModelo() + " (" + ativo.getId() + ")");
        } catch (Exception e) {
            System.out.println("Não foi possível cadastrar o ativo: " + e.getMessage());
        }
    }

    public void abrirChamado(ChamadoSuporte chamado) {
        try {
            chamadoRepository.salvar(chamado);
            notificar("Chamado aberto: " + chamado.getTitulo() + " (" + chamado.getId() + ")");
        } catch (Exception e) {
            System.out.println("Não foi possível abrir o chamado: " + e.getMessage());
        }
    }

    public void listarResumo() {
        try {
            List<AtivoTI> ativos = ativoRepository.listar();
            List<ChamadoSuporte> chamados = chamadoRepository.listar();

            System.out.println("==== RESUMO DO INVENTÁRIO ====");
            System.out.println("Ativos (" + ativos.size() + "):");
            if (ativos.isEmpty()) {
                System.out.println("  (nenhum ativo cadastrado)");
            } else {
                for (AtivoTI ativo : ativos) {
                    System.out.println("  " + ativo);
                }
            }

            System.out.println("Chamados (" + chamados.size() + "):");
            if (chamados.isEmpty()) {
                System.out.println("  (nenhum chamado aberto)");
            } else {
                for (ChamadoSuporte chamado : chamados) {
                    System.out.println("  " + chamado);
                }
            }
            System.out.println("==============================");
        } catch (Exception e) {
            System.out.println("Não foi possível listar o resumo: " + e.getMessage());
        }
    }

    @Override
    public void notificar(String mensagem) {
        System.out.println("[NOTIFICAÇÃO] " + mensagem);
    }
}
