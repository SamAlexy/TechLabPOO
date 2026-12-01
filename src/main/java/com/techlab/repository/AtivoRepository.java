package com.techlab.repository;

import com.techlab.exception.EquipamentoNaoEncontradoException;
import com.techlab.interfaces.IPersistencia;
import com.techlab.model.AtivoTI;
import com.techlab.model.DispositivoRede;
import com.techlab.model.EstacaoTrabalho;
import com.techlab.model.Servidor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório de ativos de TI em memória, com persistência simples em CSV.
 */
public class AtivoRepository implements IPersistencia<AtivoTI> {

    private final Map<String, AtivoTI> ativos = new LinkedHashMap<>();
    private final Path arquivo = Paths.get("dados", "ativos.csv");

    public AtivoRepository() {
        carregar();
    }

    // ------------------------------------------------------------------
    // IPersistencia
    // ------------------------------------------------------------------

    @Override
    public void salvar(AtivoTI ativo) throws Exception {
        if (ativo == null || ativo.getId() == null || ativo.getId().isBlank()) {
            throw new IllegalArgumentException("Ativo sem identificador não pode ser salvo.");
        }
        ativos.put(ativo.getId(), ativo);
        escrever();
    }

    @Override
    public List<AtivoTI> listar() throws Exception {
        return new ArrayList<>(ativos.values());
    }

    @Override
    public void atualizar(AtivoTI ativo) throws Exception {
        if (ativo == null || ativo.getId() == null) {
            throw new EquipamentoNaoEncontradoException("Ativo inválido para atualização.");
        }
        if (!ativos.containsKey(ativo.getId())) {
            throw new EquipamentoNaoEncontradoException(
                    "Ativo com id '" + ativo.getId() + "' não encontrado para atualização.");
        }
        ativos.put(ativo.getId(), ativo);
        escrever();
    }

    /** Remove pelo identificador. */
    public void excluir(String id) throws Exception {
        if (!ativos.containsKey(id)) {
            throw new EquipamentoNaoEncontradoException("Ativo com id '" + id + "' não encontrado para exclusão.");
        }
        ativos.remove(id);
        escrever();
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public AtivoTI buscarPorId(String id) throws EquipamentoNaoEncontradoException {
        AtivoTI ativo = ativos.get(id);
        if (ativo == null) {
            throw new EquipamentoNaoEncontradoException("Ativo com id '" + id + "' não encontrado.");
        }
        return ativo;
    }

    public AtivoTI buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (AtivoTI ativo : ativos.values()) {
            if (codigo.equals(ativo.getCodigoPatrimonio())) {
                return ativo;
            }
        }
        return null;
    }

    public List<AtivoTI> filtrarPorStatus(String status) {
        List<AtivoTI> resultado = new ArrayList<>();
        for (AtivoTI ativo : ativos.values()) {
            if (ativo.getStatus() != null && ativo.getStatus().equalsIgnoreCase(status)) {
                resultado.add(ativo);
            }
        }
        return resultado;
    }

    public List<AtivoTI> ordenarPorModelo() {
        List<AtivoTI> resultado = new ArrayList<>(ativos.values());
        resultado.sort(Comparator.comparing(
                a -> a.getModelo() == null ? "" : a.getModelo(),
                String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    // ------------------------------------------------------------------
    // Persistência CSV: id;codigoPatrimonio;modelo;dataAquisicao;status;tipo;extra1;extra2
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
            if (campos.length < 8) {
                continue;
            }
            try {
                AtivoTI ativo = reconstruir(campos);
                ativos.put(ativo.getId(), ativo);
            } catch (RuntimeException e) {
                // linha inválida é ignorada para não impedir o carregamento das demais
            }
        }
    }

    private AtivoTI reconstruir(String[] c) {
        String id = c[0];
        String codigo = c[1];
        String modelo = c[2];
        LocalDate data = LocalDate.parse(c[3]);
        String status = c[4];
        String tipo = c[5];
        String extra1 = c[6];
        String extra2 = c[7];

        switch (tipo) {
            case "Servidor":
                return new Servidor(id, codigo, modelo, data, status,
                        Integer.parseInt(extra1), extra2);
            case "EstacaoTrabalho":
                return new EstacaoTrabalho(id, codigo, modelo, data, status,
                        extra1, Integer.parseInt(extra2));
            case "DispositivoRede":
                return new DispositivoRede(id, codigo, modelo, data, status,
                        extra1, extra2);
            default:
                throw new IllegalArgumentException("Tipo desconhecido: " + tipo);
        }
    }

    private void escrever() throws IOException {
        if (arquivo.getParent() != null) {
            Files.createDirectories(arquivo.getParent());
        }
        List<String> linhas = new ArrayList<>();
        for (AtivoTI ativo : ativos.values()) {
            String extra1 = "";
            String extra2 = "";
            if (ativo instanceof Servidor) {
                extra1 = String.valueOf(((Servidor) ativo).getQuantidadeRamGB());
                extra2 = ((Servidor) ativo).getSistemaOperacional();
            } else if (ativo instanceof EstacaoTrabalho) {
                extra1 = ((EstacaoTrabalho) ativo).getProcessador();
                extra2 = String.valueOf(((EstacaoTrabalho) ativo).getMemoriaGB());
            } else if (ativo instanceof DispositivoRede) {
                extra1 = ((DispositivoRede) ativo).getEnderecoIp();
                extra2 = ((DispositivoRede) ativo).getMacAddress();
            }
            linhas.add(String.join(";",
                   limpo(ativo.getId()),
                   limpo(ativo.getCodigoPatrimonio()),
                   limpo(ativo.getModelo()),
                   ativo.getDataAquisicao() == null ? "" : ativo.getDataAquisicao().toString(),
                   limpo(ativo.getStatus()),
                   limpo(ativo.getTipo()),
                   limpo(extra1),
                   limpo(extra2)));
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
