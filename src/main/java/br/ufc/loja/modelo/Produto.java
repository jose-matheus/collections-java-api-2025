package br.ufc.loja.modelo;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Produto do catálogo. Dois produtos são iguais quando têm o mesmo código,
 * o que permite guardá-los em Set e usá-los como chave de Map.
 */
public record Produto(String codigo, String nome, Categoria categoria, BigDecimal preco) {

    public Produto {
        Objects.requireNonNull(codigo, "código obrigatório");
        Objects.requireNonNull(nome, "nome obrigatório");
        Objects.requireNonNull(categoria, "categoria obrigatória");
        Objects.requireNonNull(preco, "preço obrigatório");
        codigo = codigo.trim().toUpperCase();
        nome = nome.trim();
        if (codigo.isEmpty() || nome.isEmpty()) {
            throw new IllegalArgumentException("código e nome não podem ficar vazios");
        }
        if (preco.signum() < 0) {
            throw new IllegalArgumentException("preço não pode ser negativo");
        }
    }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof Produto p && p.codigo.equals(codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }
}
