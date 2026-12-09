package br.ufc.loja.persistencia;

import br.ufc.loja.servico.Estoque;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArquivoCsvTest {

    @TempDir
    Path pasta;

    @Test
    void carregaLinhasValidasEApontaAsInvalidas() throws Exception {
        var arquivo = pasta.resolve("estoque.csv");
        Files.writeString(arquivo, """
                codigo;nome;categoria;preco;quantidade
                A1;Arroz;alimentos;25,90;10
                X9;Sem categoria;NAOEXISTE;1.00;1
                B1;Água;BEBIDAS;3.00
                """, StandardCharsets.UTF_8);
        var estoque = new Estoque();

        var problemas = ArquivoCsv.carregar(arquivo, estoque);

        assertEquals(1, estoque.todos().size());
        assertEquals(2, problemas.size());
        assertTrue(problemas.get(0).startsWith("linha 3"));
    }

    @Test
    void salvarECarregarDeNovoDaOMesmoEstoque() throws Exception {
        var origem = new Estoque();
        ArquivoCsv.carregar(Path.of("dados/estoque.csv"), origem);
        origem.baixa("A001", 5);
        var arquivo = pasta.resolve("sub/saida.csv");

        ArquivoCsv.salvar(arquivo, origem);
        var copia = new Estoque();
        var problemas = ArquivoCsv.carregar(arquivo, copia);

        assertTrue(problemas.isEmpty());
        assertEquals(origem.todos(), copia.todos());
        assertEquals(35, copia.quantidade("A001"));
        assertEquals(0, origem.valorTotal().compareTo(copia.valorTotal()));
    }
}
