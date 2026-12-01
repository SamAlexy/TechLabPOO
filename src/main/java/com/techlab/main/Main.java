package com.techlab.main;

import com.techlab.model.AtivoTI;
import com.techlab.model.ChamadoSuporte;
import com.techlab.model.DispositivoRede;
import com.techlab.model.EstacaoTrabalho;
import com.techlab.model.Servidor;
import com.techlab.repository.AtivoRepository;
import com.techlab.repository.ChamadoRepository;
import com.techlab.service.InventoryService;

import java.time.LocalDate;

/**
 * Ponto de entrada da aplicação TechLab.
 */
public class Main {

    public static void main(String[] args) {
        AtivoRepository ativoRepository = new AtivoRepository();
        ChamadoRepository chamadoRepository = new ChamadoRepository(ativoRepository);
        InventoryService service = new InventoryService(ativoRepository, chamadoRepository);

        LocalDate hoje = LocalDate.now();

        Servidor servidor = new Servidor("ATV-001", "PAT-1001", "PowerEdge R640", hoje.minusDays(120),
                "Ativo", 64, "Ubuntu Server 22.04");
        EstacaoTrabalho estacao = new EstacaoTrabalho("ATV-002", "PAT-1002", "OptiPlex 7010", hoje.minusDays(90),
                "Ativo", "Intel Core i7", 16);
        DispositivoRede dispositivo = new DispositivoRede("ATV-003", "PAT-1003", "Catalyst 2960", hoje.minusDays(60),
                "Ativo", "192.168.0.10", "00:1B:44:11:3A:B7");

        service.cadastrarAtivo(servidor);
        service.cadastrarAtivo(estacao);
        service.cadastrarAtivo(dispositivo);

        ChamadoSuporte chamado1 = new ChamadoSuporte("CH-001", "Servidor com lentidão",
                "Alta latência nas consultas do banco de dados.", "Alta", hoje, servidor);
        ChamadoSuporte chamado2 = new ChamadoSuporte("CH-002", "Estação sem conexão",
                "Usuário relata falha intermitente de rede.", "Média", hoje, estacao);

        service.abrirChamado(chamado1);
        service.abrirChamado(chamado2);

        service.listarResumo();

        try {
            AtivoTI alvo = ativoRepository.buscarPorId("ATV-002");
            alvo.setStatus("Manutenção");
            ativoRepository.atualizar(alvo);
            service.notificar("Status do ativo ATV-002 atualizado para Manutenção.");

            ativoRepository.excluir("ATV-003");
            service.notificar("Ativo ATV-003 excluído.");
        } catch (Exception e) {
            System.out.println("Não foi possível concluir a atualização/exclusão: " + e.getMessage());
        }

        service.listarResumo();
    }
}
