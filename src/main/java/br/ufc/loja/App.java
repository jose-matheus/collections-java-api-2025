package br.ufc.loja;

import br.ufc.loja.modelo.Categoria;
import br.ufc.loja.modelo.Pedido;
import br.ufc.loja.modelo.Produto;
import br.ufc.loja.persistencia.ArquivoCsv;
import br.ufc.loja.servico.Loja;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.Scanner;

/** Menu em linha de comando. Uso: java -jar loja.jar [arquivo-do-estoque.csv] */
public class App {

    private static final NumberFormat REAIS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private final Loja loja = new Loja();
    private final Scanner entrada = new Scanner(System.in);
    private final Path arquivo;

    App(Path arquivo) {
        this.arquivo = arquivo;
    }

    public static void main(String[] args) throws IOException {
        var arquivo = Path.of(args.length > 0 ? args[0] : "dados/estoque.csv");
        new App(arquivo).executar();
    }

    void executar() throws IOException {
        if (Files.exists(arquivo)) {
            var problemas = ArquivoCsv.carregar(arquivo, loja.estoque());
            System.out.println(loja.estoque().todos().size() + " produto(s) carregado(s) de " + arquivo);
            problemas.forEach(p -> System.out.println("  aviso: " + p));
        }
        loja.criarCupom("UFC10", 10);

        while (true) {
            System.out.println("""

                    ===== LOJA =====
                    1  Listar produtos          7  Ver carrinho
                    2  Buscar por nome          8  Fechar pedido
                    3  Listar por categoria     9  Histórico de pedidos
                    4  Ordenar por preço        10 Relatórios
                    5  Cadastrar produto        11 Entrada de estoque
                    6  Adicionar ao carrinho    0  Salvar e sair""");
            var opcao = ler("Opção");
            try {
                switch (opcao) {
                    case "1" -> listar(loja.estoque().todos());
                    case "2" -> listar(loja.estoque().buscarPorNome(ler("Parte do nome")));
                    case "3" -> listar(loja.estoque().daCategoria(Categoria.deTexto(ler("Categoria " + Arrays.toString(Categoria.values())))));
                    case "4" -> listar(loja.estoque().ordenadosPorPreco(!ler("Crescente? (s/n)").equalsIgnoreCase("n")));
                    case "5" -> cadastrar();
                    case "6" -> loja.carrinho().adicionar(ler("Código"), Integer.parseInt(ler("Quantidade")));
                    case "7" -> verCarrinho();
                    case "8" -> mostrar(loja.fecharPedido(ler("Nome do cliente"), ler("Cupom (Enter para nenhum)")));
                    case "9" -> loja.historico().forEach(this::mostrar);
                    case "10" -> relatorios();
                    case "11" -> loja.estoque().entrada(ler("Código"), Integer.parseInt(ler("Quantidade")));
                    case "0" -> {
                        ArquivoCsv.salvar(arquivo, loja.estoque());
                        System.out.println("Estoque salvo em " + arquivo + ". Até mais!");
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private String ler(String rotulo) {
        System.out.print(rotulo + ": ");
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "0";
    }

    private void cadastrar() {
        var produto = new Produto(ler("Código"), ler("Nome"),
                Categoria.deTexto(ler("Categoria " + Arrays.toString(Categoria.values()))),
                new BigDecimal(ler("Preço").replace(',', '.')));
        loja.estoque().cadastrar(produto, Integer.parseInt(ler("Quantidade inicial")));
        System.out.println("Produto cadastrado.");
    }

    private void listar(Collection<Produto> produtos) {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto.");
            return;
        }
        System.out.printf("%-8s %-30s %-12s %12s %6s%n", "CÓDIGO", "NOME", "CATEGORIA", "PREÇO", "QTD");
        for (var p : produtos) {
            System.out.printf("%-8s %-30s %-12s %12s %6d%n", p.codigo(), p.nome(), p.categoria(),
                    REAIS.format(p.preco()), loja.estoque().quantidade(p.codigo()));
        }
    }

    private void verCarrinho() {
        if (loja.carrinho().vazio()) {
            System.out.println("Carrinho vazio.");
            return;
        }
        loja.carrinho().itens().forEach(i -> System.out.printf("%3d x %-30s %12s%n",
                i.quantidade(), i.produto().nome(), REAIS.format(i.subtotal())));
        System.out.println("Total: " + REAIS.format(loja.carrinho().total()));
    }

    private void mostrar(Pedido pedido) {
        System.out.printf("Pedido #%d - %s - %s%n", pedido.numero(), pedido.cliente(), pedido.data().toLocalDate());
        pedido.itens().forEach(i -> System.out.printf("   %3d x %-28s %12s%n",
                i.quantidade(), i.produto().nome(), REAIS.format(i.subtotal())));
        if (pedido.desconto().signum() > 0) {
            System.out.println("   Desconto: -" + REAIS.format(pedido.desconto()));
        }
        System.out.println("   Total: " + REAIS.format(pedido.total()));
    }

    private void relatorios() {
        System.out.println("Valor do estoque: " + REAIS.format(loja.estoque().valorTotal()));
        System.out.println("Faturamento: " + REAIS.format(loja.faturamentoTotal()));
        System.out.println("Faturamento por categoria:");
        loja.faturamentoPorCategoria().forEach((c, v) -> System.out.printf("   %-12s %12s%n", c, REAIS.format(v)));
        System.out.println("Mais vendidos:");
        loja.maisVendidos(5).forEach(e -> System.out.printf("   %-30s %d un.%n", e.getKey().nome(), e.getValue()));
        System.out.println("Estoque baixo (até 5 un.):");
        loja.estoque().abaixoDoMinimo(5).forEach(p -> System.out.printf("   %-30s %d un.%n",
                p.nome(), loja.estoque().quantidade(p.codigo())));
    }
}
