package br.ufc.loja.modelo;

import java.math.BigDecimal;

public record ItemPedido(Produto produto, int quantidade) {

    public ItemPedido {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("quantidade precisa ser maior que zero");
        }
    }

    public BigDecimal subtotal() {
        return produto.preco().multiply(BigDecimal.valueOf(quantidade));
    }
}
