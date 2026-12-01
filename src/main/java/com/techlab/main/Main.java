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
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Ponto de entrada da aplicação TechLab, com menu interativo em português.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        AtivoRepository ativoRepository = new AtivoRepository();
        ChamadoRepository chamadoRepository = new ChamadoRepository(ativoRepository);
        InventoryService service = new InventoryService(ativoRepository, chamadoRepository);

        System.out.println("=== Bem-vindo ao TechLab ===");
        String resposta = ler(scanner, "Deseja carregar dados de exemplo? (s/n):");
        if (resposta.equalsIgnoreCase("s")) {
            carregarDadosDeExemplo(service);
        }

        service.listarResumo();

        boolean executando = true;
        while (executando) {
            try {
                exibirMenu();
                int opcao = Integer.parseInt(ler(scanner, "Escolha uma opção:"));

                switch (opcao) {
                    case 1:
                        listarAtivos(ativoRepository);
                        break;
                    case 2:
                        listarChamados(chamadoRepository);
                        break;
                    case 3:
                        cadastrarAtivo(scanner, service);
                        break;
                    case 4:
                        abrirChamado(scanner, ativoRepository, service);
                        break;
                    case 5:
                        atualizarStatus(scanner, ativoRepository, service);
                        break;
                    case 6:
                        excluirAtivo(scanner, ativoRepository, service);
                        break;
                    case 7:
                        filtrarAtivosPorStatus(scanner, ativoRepository);
                        break;
                    case 8:
                        listarAtivosOrdenadosPorModelo(ativoRepository);
                        break;
                    case 9:
                        System.out.println("Encerrando o programa. Até logo!");
                        executando = false;
                        break;
                    default:
                        System.out.println("Opção inválida. Digite um número de 1 a 9.");
                }
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida! Use o formato AAAA-MM-DD (exemplo: 2026-11-30).");
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite um número inteiro quando solicitado.");
            } catch (Exception e) {
                System.out.println("Não foi possível concluir a operação: " + e.getMessage());
            }
        }

        scanner.close();
    }

    /** Carga inicial de exemplo, igual à demonstração anterior. */
    private static void carregarDadosDeExemplo(InventoryService service) {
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
    }

    private static void exibirMenu() {
        System.out.println();
        System.out.println("==== MENU TECHLAB ====");
        System.out.println("1. Listar ativos");
        System.out.println("2. Listar chamados");
        System.out.println("3. Cadastrar ativo");
        System.out.println("4. Abrir chamado");
        System.out.println("5. Atualizar status de ativo");
        System.out.println("6. Excluir ativo");
        System.out.println("7. Filtrar ativos por status");
        System.out.println("8. Ordenar ativos por modelo e listar");
        System.out.println("9. Sair");
    }

    private static String ler(Scanner scanner, String mensagem) {
        System.out.print(mensagem + " ");
        return scanner.nextLine().trim();
    }

    private static void listarAtivos(AtivoRepository ativoRepository) throws Exception {
        imprimirAtivos(ativoRepository.listar());
    }

    private static void listarChamados(ChamadoRepository chamadoRepository) throws Exception {
        List<ChamadoSuporte> chamados = chamadoRepository.listar();
        System.out.println("Chamados (" + chamados.size() + "):");
        if (chamados.isEmpty()) {
            System.out.println("  (nenhum chamado aberto)");
        } else {
            for (ChamadoSuporte chamado : chamados) {
                System.out.println("  " + chamado);
            }
        }
    }

    private static void cadastrarAtivo(Scanner scanner, InventoryService service) {
        String tipo = ler(scanner, "Tipo (1=Servidor, 2=EstacaoTrabalho, 3=DispositivoRede):");
        String id = ler(scanner, "ID do ativo:");
        String codigo = ler(scanner, "Código de patrimônio:");
        String modelo = ler(scanner, "Modelo:");
        LocalDate data = LocalDate.parse(ler(scanner, "Data de aquisição (AAAA-MM-DD):"));
        String status = ler(scanner, "Status (ex.: Ativo, Manutenção, Inativo):");

        AtivoTI ativo;
        switch (Integer.parseInt(tipo)) {
            case 1: {
                int ram = Integer.parseInt(ler(scanner, "Quantidade de RAM (GB):"));
                String sistemaOperacional = ler(scanner, "Sistema operacional:");
                ativo = new Servidor(id, codigo, modelo, data, status, ram, sistemaOperacional);
                break;
            }
            case 2: {
                String processador = ler(scanner, "Processador:");
                int memoria = Integer.parseInt(ler(scanner, "Memória (GB):"));
                ativo = new EstacaoTrabalho(id, codigo, modelo, data, status, processador, memoria);
                break;
            }
            case 3: {
                String ip = ler(scanner, "Endereço IP:");
                String mac = ler(scanner, "MAC address:");
                ativo = new DispositivoRede(id, codigo, modelo, data, status, ip, mac);
                break;
            }
            default:
                System.out.println("Tipo inválido. Cadastro cancelado.");
                return;
        }

        service.cadastrarAtivo(ativo);
    }

    private static void abrirChamado(Scanner scanner, AtivoRepository ativoRepository, InventoryService service) {
        String id = ler(scanner, "ID do chamado:");
        String titulo = ler(scanner, "Título:");
        String descricao = ler(scanner, "Descrição:");
        String prioridade = ler(scanner, "Prioridade (Baixa, Média, Alta):");
        LocalDate data = LocalDate.parse(ler(scanner, "Data de abertura (AAAA-MM-DD):"));
        String idAtivo = ler(scanner, "ID do ativo relacionado (deixe em branco se não houver):");

        AtivoTI ativo = null;
        if (!idAtivo.isEmpty()) {
            try {
                ativo = ativoRepository.buscarPorId(idAtivo);
            } catch (Exception e) {
                System.out.println("Ativo '" + idAtivo + "' não encontrado. O chamado ficará sem ativo relacionado.");
            }
        }

        service.abrirChamado(new ChamadoSuporte(id, titulo, descricao, prioridade, data, ativo));
    }

    private static void atualizarStatus(Scanner scanner, AtivoRepository ativoRepository, InventoryService service)
            throws Exception {
        String id = ler(scanner, "ID do ativo:");
        String novoStatus = ler(scanner, "Novo status:");

        AtivoTI ativo = ativoRepository.buscarPorId(id);
        ativo.setStatus(novoStatus);
        ativoRepository.salvar(ativo);
        service.notificar("Status do ativo " + id + " atualizado para " + novoStatus + ".");
    }

    private static void excluirAtivo(Scanner scanner, AtivoRepository ativoRepository, InventoryService service)
            throws Exception {
        String id = ler(scanner, "ID do ativo a excluir:");
        ativoRepository.excluir(id);
        service.notificar("Ativo " + id + " excluído.");
    }

    private static void filtrarAtivosPorStatus(Scanner scanner, AtivoRepository ativoRepository) {
        String status = ler(scanner, "Status para filtrar:");
        imprimirAtivos(ativoRepository.filtrarPorStatus(status));
    }

    private static void listarAtivosOrdenadosPorModelo(AtivoRepository ativoRepository) {
        imprimirAtivos(ativoRepository.ordenarPorModelo());
    }

    private static void imprimirAtivos(List<AtivoTI> ativos) {
        System.out.println("Ativos (" + ativos.size() + "):");
        if (ativos.isEmpty()) {
            System.out.println("  (nenhum ativo encontrado)");
        } else {
            for (AtivoTI ativo : ativos) {
                System.out.println("  " + ativo);
            }
        }
    }
}
