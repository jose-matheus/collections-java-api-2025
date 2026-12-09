package br.ufc.loja.servico;

import br.ufc.loja.modelo.Categoria;
import br.ufc.loja.modelo.ItemPedido;
import br.ufc.loja.modelo.Pedido;
import br.ufc.loja.modelo.Produto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** Junta estoque, carrinho, cupons e histórico de pedidos. */
public class Loja {

    private final Estoque estoque = new Estoque();
    private final Carrinho carrinho = new Carrinho(estoque);
    private final Map<String, Integer> cuponsPercentuais = new HashMap<>();
    // Pilha do histórico: o pedido mais recente fica no topo.
    private final Deque<Pedido> pedidos = new ArrayDeque<>();
    private final Clock relogio;
    private int proximoNumero = 1;

    public Loja() {
        this(Clock.systemDefaultZone());
    }

    public Loja(Clock relogio) {
        this.relogio = relogio;
    }

    public Estoque estoque() {
        return estoque;
    }

    public Carrinho carrinho() {
        return carrinho;
    }

    public void criarCupom(String codigo, int percentual) {
        if (percentual <= 0 || percentual > 90) {
            throw new IllegalArgumentException("o desconto do cupom vai de 1% a 90%");
        }
        cuponsPercentuais.put(codigo.trim().toUpperCase(), percentual);
    }

    /** Fecha o carrinho: dá baixa no estoque, aplica o cupom e guarda o pedido no histórico. */
    public Pedido fecharPedido(String cliente, String cupom) {
        if (carrinho.vazio()) {
            throw new IllegalStateException("o carrinho está vazio");
        }
        var itens = carrinho.itens();
        // Confere tudo antes de dar baixa, para não deixar o estoque pela metade.
        for (var item : itens) {
            if (item.quantidade() > estoque.quantidade(item.produto().codigo())) {
                throw new IllegalStateException("estoque insuficiente de " + item.produto().nome());
            }
        }
        var bruto = carrinho.total();
        var desconto = BigDecimal.ZERO;
        if (cupom != null && !cupom.isBlank()) {
            var percentual = cuponsPercentuais.get(cupom.trim().toUpperCase());
            if (percentual == null) {
                throw new IllegalArgumentException("cupom " + cupom + " não existe");
            }
            desconto = bruto.multiply(BigDecimal.valueOf(percentual)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        itens.forEach(item -> estoque.baixa(item.produto().codigo(), item.quantidade()));
        var pedido = new Pedido(proximoNumero++, cliente, LocalDateTime.now(relogio), itens, desconto);
        pedidos.push(pedido);
        carrinho.esvaziar();
        return pedido;
    }

    public List<Pedido> historico() {
        return List.copyOf(pedidos);
    }

    public List<Pedido> pedidosDoCliente(String cliente) {
        return pedidos.stream().filter(p -> p.cliente().equalsIgnoreCase(cliente.trim())).toList();
    }

    /** Os N produtos com mais unidades vendidas. Empate: ordem alfabética. */
    public List<Map.Entry<Produto, Integer>> maisVendidos(int n) {
        Map<Produto, Integer> vendidos = new HashMap<>();
        for (var pedido : pedidos) {
            for (ItemPedido item : pedido.itens()) {
                vendidos.merge(item.produto(), item.quantidade(), Integer::sum);
            }
        }
        return vendidos.entrySet().stream()
                .sorted(Map.Entry.<Produto, Integer>comparingByValue().reversed()
                        .thenComparing(e -> e.getKey().nome()))
                .limit(n)
                .toList();
    }

    /** Faturamento bruto por categoria, na ordem em que as categorias foram declaradas. */
    public Map<Categoria, BigDecimal> faturamentoPorCategoria() {
        return pedidos.stream()
                .flatMap(p -> p.itens().stream())
                .collect(Collectors.groupingBy(i -> i.produto().categoria(),
                        () -> new EnumMap<>(Categoria.class),
                        Collectors.reducing(BigDecimal.ZERO, ItemPedido::subtotal, BigDecimal::add)));
    }

    public BigDecimal faturamentoTotal() {
        return pedidos.stream().map(Pedido::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
