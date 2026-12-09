package br.ufc.loja.modelo;

public enum Categoria {
    ALIMENTOS,
    BEBIDAS,
    LIMPEZA,
    HIGIENE,
    PAPELARIA,
    ELETRONICOS;

    public static Categoria deTexto(String texto) {
        return Categoria.valueOf(texto.trim().toUpperCase());
    }
}
