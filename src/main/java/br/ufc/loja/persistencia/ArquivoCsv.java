package br.ufc.loja.persistencia;

import br.ufc.loja.modelo.Categoria;
import br.ufc.loja.modelo.Produto;
import br.ufc.loja.servico.Estoque;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê e grava o estoque em CSV separado por ponto e vírgula:
 * codigo;nome;categoria;preco;quantidade
 */
public final class ArquivoCsv {

    private static final String CABECALHO = "codigo;nome;categoria;preco;quantidade";

    private ArquivoCsv() {
    }

    /** Carrega o arquivo no estoque e devolve as linhas que não puderam ser lidas. */
    public static List<String> carregar(Path arquivo, Estoque estoque) throws IOException {
        var problemas = new ArrayList<String>();
        var linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            var linha = linhas.get(i).strip();
            if (linha.isEmpty() || linha.equalsIgnoreCase(CABECALHO)) {
                continue;
            }
            try {
                var campos = linha.split(";", -1);
                if (campos.length != 5) {
                    throw new IllegalArgumentException("esperava 5 campos, veio " + campos.length);
                }
                var produto = new Produto(campos[0], campos[1], Categoria.deTexto(campos[2]),
                        new BigDecimal(campos[3].trim().replace(',', '.')));
                estoque.cadastrar(produto, Integer.parseInt(campos[4].trim()));
            } catch (RuntimeException e) {
                problemas.add("linha " + (i + 1) + ": " + e.getMessage());
            }
        }
        return problemas;
    }

    public static void salvar(Path arquivo, Estoque estoque) throws IOException {
        var linhas = new ArrayList<String>();
        linhas.add(CABECALHO);
        for (var p : estoque.todos()) {
            linhas.add(String.join(";", p.codigo(), p.nome().replace(";", ","), p.categoria().name(),
                    p.preco().toPlainString(), String.valueOf(estoque.quantidade(p.codigo()))));
        }
        if (arquivo.getParent() != null) {
            Files.createDirectories(arquivo.getParent());
        }
        Files.write(arquivo, linhas, StandardCharsets.UTF_8);
    }
}
