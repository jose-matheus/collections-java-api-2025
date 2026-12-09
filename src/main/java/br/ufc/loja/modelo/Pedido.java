package br.ufc.loja.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/** Pedido fechado. A lista de itens é imutável depois que o pedido existe. */
public record Pedido(int numero, String cliente, LocalDateTime data, List<ItemPedido> itens, BigDecimal desconto) {

    public Pedido {
        itens = List.copyOf(itens);
    }

    public BigDecimal bruto() {
        return itens.stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal total() {
        return bruto().subtract(desconto).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
