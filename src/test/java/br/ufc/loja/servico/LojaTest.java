package br.ufc.loja.servico;

import br.ufc.loja.modelo.Categoria;
import br.ufc.loja.modelo.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class LojaTest {

    private Loja loja;

    @BeforeEach
    void preparar() {
        loja = new Loja(Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneId.of("America/Fortaleza")));
        loja.estoque().cadastrar(new Produto("C1", "Caderno", Categoria.PAPELARIA, new BigDecimal("30.00")), 5);
        loja.estoque().cadastrar(new Produto("K1", "Caneta", Categoria.PAPELARIA, new BigDecimal("2.00")), 100);
        loja.estoque().cadastrar(new Produto("F1", "Fone", Categoria.ELETRONICOS, new BigDecimal("50.00")), 3);
        loja.criarCupom("ufc10", 10);
    }

    @Test
    void carrinhoSomaQuantidadesDoMesmoProduto() {
        loja.carrinho().adicionar("K1", 3);
        loja.carrinho().adicionar("k1", 2);
        assertEquals(1, loja.carrinho().itens().size());
        assertEquals(5, loja.carrinho().itens().get(0).quantidade());
    }

    @Test
    void carrinhoNaoPassaDoEstoque() {
        loja.carrinho().adicionar("F1", 2);
        assertThrows(IllegalStateException.class, () -> loja.carrinho().adicionar("F1", 2));
    }

    @Test
    void fecharPedidoDaBaixaAplicaCupomEEsvaziaCarrinho() {
        loja.carrinho().adicionar("C1", 2);   // 60
        loja.carrinho().adicionar("F1", 1);   // 50

        var pedido = loja.fecharPedido("Ana", "UFC10");

        assertEquals(1, pedido.numero());
        assertEquals(0, new BigDecimal("11.00").compareTo(pedido.desconto()));
        assertEquals(0, new BigDecimal("99.00").compareTo(pedido.total()));
        assertEquals(3, loja.estoque().quantidade("C1"));
        assertEquals(2, loja.estoque().quantidade("F1"));
        assertTrue(loja.carrinho().vazio());
    }

    @Test
    void cupomInexistenteNaoMexeNoEstoque() {
        loja.carrinho().adicionar("C1", 1);
        assertThrows(IllegalArgumentException.class, () -> loja.fecharPedido("Ana", "NAOEXISTE"));
        assertEquals(5, loja.estoque().quantidade("C1"));
        assertFalse(loja.carrinho().vazio());
    }

    @Test
    void historicoMostraOMaisRecentePrimeiro() {
        loja.carrinho().adicionar("K1", 1);
        loja.fecharPedido("Ana", null);
        loja.carrinho().adicionar("K1", 1);
        loja.fecharPedido("Bruno", null);

        assertEquals("Bruno", loja.historico().get(0).cliente());
        assertEquals(1, loja.pedidosDoCliente("ana").size());
    }

    @Test
    void relatoriosDeVendas() {
        loja.carrinho().adicionar("K1", 10);
        loja.carrinho().adicionar("C1", 1);
        loja.fecharPedido("Ana", null);
        loja.carrinho().adicionar("F1", 1);
        loja.carrinho().adicionar("K1", 5);
        loja.fecharPedido("Bruno", null);

        var ranking = loja.maisVendidos(2);
        assertEquals("Caneta", ranking.get(0).getKey().nome());
        assertEquals(15, ranking.get(0).getValue());

        var porCategoria = loja.faturamentoPorCategoria();
        assertEquals(0, new BigDecimal("60.00").compareTo(porCategoria.get(Categoria.PAPELARIA)));
        assertEquals(0, new BigDecimal("50.00").compareTo(porCategoria.get(Categoria.ELETRONICOS)));
        assertEquals(0, new BigDecimal("110.00").compareTo(loja.faturamentoTotal()));
    }
}
