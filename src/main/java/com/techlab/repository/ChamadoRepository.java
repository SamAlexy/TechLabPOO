package com.techlab.repository;

import com.techlab.exception.EquipamentoNaoEncontradoException;
import com.techlab.interfaces.IPersistencia;
import com.techlab.model.AtivoTI;
import com.techlab.model.ChamadoSuporte;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório de chamados de suporte em memória, com persistência em CSV.
 * Campos: id;titulo;descricao;prioridade;dataAbertura;idAtivoRelacionado
 */
public class ChamadoRepository implements IPersistencia<ChamadoSuporte> {

    private final Map<String, ChamadoSuporte> chamados = new LinkedHashMap<>();
    private final Path arquivo = Paths.get("dados", "chamados.csv");
    private final AtivoRepository ativoRepository;

    public ChamadoRepository(AtivoRepository ativoRepository) {
        this.ativoRepository = ativoRepository;
        carregar();
    }

    // ------------------------------------------------------------------
    // IPersistencia
    // ------------------------------------------------------------------

    @Override
    public void salvar(ChamadoSuporte chamado) throws Exception {
        if (chamado == null || chamado.getId() == null || chamado.getId().isBlank()) {
            throw new IllegalArgumentException("Chamado sem identificador não pode ser salvo.");
        }
        chamados.put(chamado.getId(), chamado);
        escrever();
    }

    @Override
    public List<ChamadoSuporte> listar() throws Exception {
        return new ArrayList<>(chamados.values());
    }

    @Override
    public void atualizar(ChamadoSuporte chamado) throws Exception {
        if (chamado == null || chamado.getId() == null) {
            throw new EquipamentoNaoEncontradoException("Chamado inválido para atualização.");
        }
        if (!chamados.containsKey(chamado.getId())) {
            throw new EquipamentoNaoEncontradoException(
                    "Chamado com id '" + chamado.getId() + "' não encontrado para atualização.");
        }
        chamados.put(chamado.getId(), chamado);
        escrever();
    }

    /** Remove pelo identificador. */
    public void excluir(String id) throws Exception {
        if (!chamados.containsKey(id)) {
            throw new EquipamentoNaoEncontradoException(
                    "Chamado com id '" + id + "' não encontrado para exclusão.");
        }
        chamados.remove(id);
        escrever();
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public ChamadoSuporte buscarPorId(String id) throws EquipamentoNaoEncontradoException {
        ChamadoSuporte chamado = chamados.get(id);
        if (chamado == null) {
            throw new EquipamentoNaoEncontradoException("Chamado com id '" + id + "' não encontrado.");
        }
        return chamado;
    }

    public List<ChamadoSuporte> listarPorAtivo(String idAtivo) {
        List<ChamadoSuporte> resultado = new ArrayList<>();
        for (ChamadoSuporte chamado : chamados.values()) {
            AtivoTI ativo = chamado.getAtivoRelacionado();
            if (ativo != null && ativo.getId() != null && ativo.getId().equals(idAtivo)) {
                resultado.add(chamado);
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // Persistência CSV
    // ------------------------------------------------------------------

    private void carregar() {
        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return; // arquivo inexistente == lista vazia
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler " + arquivo, e);
        }

        for (String linha : linhas) {
            if (linha == null || linha.isBlank()) {
                continue;
            }
            String[] campos = linha.split(";", -1);
            if (campos.length < 6) {
                continue;
            }
            try {
                AtivoTI ativo = null;
                String idAtivo = campos[5].trim();
                if (!idAtivo.isEmpty() && ativoRepository != null) {
                    try {
                        ativo = ativoRepository.buscarPorId(idAtivo);
                    } catch (EquipamentoNaoEncontradoException e) {
                        ativo = null;
                    }
                }
                ChamadoSuporte chamado = new ChamadoSuporte(
                        campos[0], campos[1], campos[2], campos[3],
                        LocalDate.parse(campos[4]), ativo);
                chamados.put(chamado.getId(), chamado);
            } catch (RuntimeException e) {
                // linha inválida é ignorada
            }
        }
    }

    private void escrever() throws IOException {
        if (arquivo.getParent() != null) {
            Files.createDirectories(arquivo.getParent());
        }
        List<String> linhas = new ArrayList<>();
        for (ChamadoSuporte chamado : chamados.values()) {
            AtivoTI ativo = chamado.getAtivoRelacionado();
            linhas.add(String.join(";",
                    limpo(chamado.getId()),
                    limpo(chamado.getTitulo()),
                    limpo(chamado.getDescricao()),
                    limpo(chamado.getPrioridade()),
                    chamado.getDataAbertura() == null ? "" : chamado.getDataAbertura().toString(),
                    ativo == null ? "" : limpo(ativo.getId())));
        }
        Files.write(arquivo, linhas, StandardCharsets.UTF_8);
    }

    private String limpo(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace(';', ',').replace('\n', ' ').replace('\r', ' ');
    }
}
