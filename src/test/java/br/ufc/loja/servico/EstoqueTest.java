package br.ufc.loja.servico;

import br.ufc.loja.modelo.Categoria;
import br.ufc.loja.modelo.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class EstoqueTest {

    private Estoque estoque;

    private static Produto produto(String codigo, String nome, Categoria categoria, String preco) {
        return new Produto(codigo, nome, categoria, new BigDecimal(preco));
    }

    @BeforeEach
    void preparar() {
        estoque = new Estoque();
        estoque.cadastrar(produto("a1", "Feijão", Categoria.ALIMENTOS, "8.00"), 10);
        estoque.cadastrar(produto("A2", "Arroz", Categoria.ALIMENTOS, "25.00"), 2);
        estoque.cadastrar(produto("B1", "Água", Categoria.BEBIDAS, "3.00"), 50);
    }

    @Test
    void codigoEhNormalizadoEBuscaIgnoraCaixa() {
        assertEquals("Feijão", estoque.buscar("A1").nome());
        assertEquals(10, estoque.quantidade("a1"));
    }

    @Test
    void naoAceitaCodigoRepetido() {
        assertThrows(IllegalArgumentException.class,
                () -> estoque.cadastrar(produto("A1", "Outro", Categoria.LIMPEZA, "1"), 1));
    }

    @Test
    void buscaPorNomeIgnoraAcento() {
        var achados = estoque.buscarPorNome("agua");
        assertEquals(1, achados.size());
        assertEquals("B1", achados.get(0).codigo());
    }

    @Test
    void categoriaVemEmOrdemAlfabetica() {
        var nomes = estoque.daCategoria(Categoria.ALIMENTOS).stream().map(Produto::nome).toList();
        assertEquals(java.util.List.of("Arroz", "Feijão"), nomes);
        assertTrue(estoque.daCategoria(Categoria.HIGIENE).isEmpty());
    }

    @Test
    void ordenaPorPrecoNosDoisSentidos() {
        assertEquals("B1", estoque.ordenadosPorPreco(true).get(0).codigo());
        assertEquals("A2", estoque.ordenadosPorPreco(false).get(0).codigo());
    }

    @Test
    void baixaNaoDeixaEstoqueNegativo() {
        assertThrows(IllegalStateException.class, () -> estoque.baixa("A2", 3));
        estoque.baixa("A2", 2);
        assertEquals(0, estoque.quantidade("A2"));
    }

    @Test
    void entradaSomaAoSaldo() {
        estoque.entrada("A2", 5);
        assertEquals(7, estoque.quantidade("A2"));
    }

    @Test
    void abaixoDoMinimoVemDoMenorSaldoParaOMaior() {
        var baixos = estoque.abaixoDoMinimo(10);
        assertEquals(java.util.List.of("A2", "A1"), baixos.stream().map(Produto::codigo).toList());
    }

    @Test
    void valorTotalDoEstoque() {
        // 8*10 + 25*2 + 3*50 = 280
        assertEquals(0, new BigDecimal("280").compareTo(estoque.valorTotal()));
    }

    @Test
    void removerTiraDeTodasAsColecoes() {
        estoque.remover("A1");
        assertThrows(NoSuchElementException.class, () -> estoque.buscar("A1"));
        assertEquals(1, estoque.daCategoria(Categoria.ALIMENTOS).size());
    }
}
