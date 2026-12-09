package br.ufc.loja.servico;

import br.ufc.loja.modelo.Categoria;
import br.ufc.loja.modelo.Produto;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.*;

/**
 * Catálogo e quantidades em estoque.
 *
 * Cada coleção foi escolhida pelo tipo de consulta que atende:
 * - LinkedHashMap codigo -> produto: busca por código em O(1) mantendo a ordem de cadastro;
 * - HashMap codigo -> quantidade: saldo de cada produto;
 * - EnumMap categoria -> TreeSet: produtos de uma categoria já em ordem alfabética, sem repetição.
 */
public class Estoque {

    private static final Comparator<Produto> POR_NOME =
            Comparator.comparing(Produto::nome, String.CASE_INSENSITIVE_ORDER).thenComparing(Produto::codigo);

    private final Map<String, Produto> produtos = new LinkedHashMap<>();
    private final Map<String, Integer> quantidades = new HashMap<>();
    private final Map<Categoria, Set<Produto>> porCategoria = new EnumMap<>(Categoria.class);

    public void cadastrar(Produto produto, int quantidadeInicial) {
        if (produtos.containsKey(produto.codigo())) {
            throw new IllegalArgumentException("já existe produto com o código " + produto.codigo());
        }
        if (quantidadeInicial < 0) {
            throw new IllegalArgumentException("quantidade inicial não pode ser negativa");
        }
        produtos.put(produto.codigo(), produto);
        quantidades.put(produto.codigo(), quantidadeInicial);
        porCategoria.computeIfAbsent(produto.categoria(), c -> new TreeSet<>(POR_NOME)).add(produto);
    }

    public void remover(String codigo) {
        var produto = buscar(codigo);
        produtos.remove(produto.codigo());
        quantidades.remove(produto.codigo());
        porCategoria.get(produto.categoria()).remove(produto);
    }

    public Produto buscar(String codigo) {
        var produto = produtos.get(codigo.trim().toUpperCase());
        if (produto == null) {
            throw new NoSuchElementException("produto " + codigo + " não encontrado");
        }
        return produto;
    }

    public int quantidade(String codigo) {
        return quantidades.get(buscar(codigo).codigo());
    }

    public void entrada(String codigo, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("a entrada precisa ser maior que zero");
        }
        quantidades.merge(buscar(codigo).codigo(), quantidade, Integer::sum);
    }

    public void baixa(String codigo, int quantidade) {
        int atual = quantidade(codigo);
        if (quantidade > atual) {
            throw new IllegalStateException("estoque insuficiente de " + codigo + ": há " + atual + ", pedido " + quantidade);
        }
        quantidades.put(buscar(codigo).codigo(), atual - quantidade);
    }

    public List<Produto> todos() {
        return List.copyOf(produtos.values());
    }

    /** Busca por parte do nome, sem diferenciar maiúsculas nem acentos. */
    public List<Produto> buscarPorNome(String trecho) {
        var procurado = semAcento(trecho);
        return produtos.values().stream()
                .filter(p -> semAcento(p.nome()).contains(procurado))
                .sorted(POR_NOME)
                .toList();
    }

    public Set<Produto> daCategoria(Categoria categoria) {
        return Collections.unmodifiableSet(porCategoria.getOrDefault(categoria, new TreeSet<>(POR_NOME)));
    }

    public List<Produto> ordenadosPorPreco(boolean crescente) {
        Comparator<Produto> comparador = Comparator.comparing(Produto::preco);
        if (!crescente) {
            comparador = comparador.reversed();
        }
        var lista = new ArrayList<>(produtos.values());
        lista.sort(comparador.thenComparing(POR_NOME));
        return lista;
    }

    /** Produtos com quantidade menor ou igual ao mínimo, do menor saldo para o maior. */
    public List<Produto> abaixoDoMinimo(int minimo) {
        return produtos.values().stream()
                .filter(p -> quantidades.get(p.codigo()) <= minimo)
                .sorted(Comparator.comparing((Produto p) -> quantidades.get(p.codigo())).thenComparing(POR_NOME))
                .toList();
    }

    public BigDecimal valorTotal() {
        return produtos.values().stream()
                .map(p -> p.preco().multiply(BigDecimal.valueOf(quantidades.get(p.codigo()))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
