package br.ufc.loja.servico;

import br.ufc.loja.modelo.ItemPedido;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Carrinho de compras. Usa LinkedHashMap para somar quantidades do mesmo produto
 * e mostrar os itens na ordem em que foram adicionados. Não mexe no estoque:
 * a baixa só acontece quando o pedido é fechado.
 */
public class Carrinho {

    private final Estoque estoque;
    private final Map<String, Integer> quantidades = new LinkedHashMap<>();

    public Carrinho(Estoque estoque) {
        this.estoque = estoque;
    }

    public void adicionar(String codigo, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("quantidade precisa ser maior que zero");
        }
        var produto = estoque.buscar(codigo);
        int desejado = quantidades.getOrDefault(produto.codigo(), 0) + quantidade;
        int disponivel = estoque.quantidade(produto.codigo());
        if (desejado > disponivel) {
            throw new IllegalStateException("só há " + disponivel + " unidade(s) de " + produto.nome());
        }
        quantidades.put(produto.codigo(), desejado);
    }

    public void remover(String codigo, int quantidade) {
        var chave = estoque.buscar(codigo).codigo();
        var atual = quantidades.get(chave);
        if (atual == null) {
            throw new IllegalArgumentException(codigo + " não está no carrinho");
        }
        if (quantidade >= atual) {
            quantidades.remove(chave);
        } else {
            quantidades.put(chave, atual - quantidade);
        }
    }

    public List<ItemPedido> itens() {
        return quantidades.entrySet().stream()
                .map(e -> new ItemPedido(estoque.buscar(e.getKey()), e.getValue()))
                .toList();
    }

    public BigDecimal total() {
        return itens().stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean vazio() {
        return quantidades.isEmpty();
    }

    public void esvaziar() {
        quantidades.clear();
    }
}
