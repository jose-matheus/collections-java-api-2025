# Loja Collections

Sistema de **estoque, carrinho e pedidos** em linha de comando, em Java 21, construído em cima da
Java Collections API. Cada estrutura foi escolhida pelo tipo de consulta que precisa atender.

> A pasta `exercicios/` guarda os exercícios de List, Set e Map do bootcamp DIO que deram origem
> a este projeto.

## Funcionalidades

- Cadastro de produtos com código, nome, categoria e preço; entrada e baixa de estoque.
- Busca por parte do nome (ignora maiúsculas e acentos), listagem por categoria e ordenação por preço.
- Carrinho que soma quantidades do mesmo produto e não deixa passar do estoque.
- Fechamento de pedido com cupom de desconto; a baixa no estoque é feita só depois de conferir todos os itens.
- Histórico de pedidos (mais recente primeiro) e pedidos por cliente.
- Relatórios: valor do estoque, faturamento total e por categoria, mais vendidos e estoque baixo.
- Estoque salvo em CSV (`dados/estoque.csv`), com aviso das linhas que não puderam ser lidas.

## Coleções usadas e por quê

| Onde | Coleção | Motivo |
|---|---|---|
| Catálogo | `LinkedHashMap<String, Produto>` | busca por código em O(1) mantendo a ordem de cadastro |
| Saldo | `HashMap<String, Integer>` + `merge` | soma de entradas sem `if` |
| Por categoria | `EnumMap<Categoria, TreeSet<Produto>>` | produtos já em ordem alfabética e sem repetição |
| Carrinho | `LinkedHashMap<String, Integer>` | junta o mesmo produto e mostra na ordem em que entrou |
| Histórico | `ArrayDeque<Pedido>` como pilha | o último pedido fica no topo |
| Mais vendidos | `HashMap<Produto, Integer>` + `Comparator` | contagem e ranking com desempate por nome |
| Faturamento | `Collectors.groupingBy` em `EnumMap` | soma por categoria na ordem do enum |

`Produto` é um `record` com `equals`/`hashCode` pelo código, por isso funciona como chave de `Map`
e elemento de `Set`. Valores em dinheiro usam `BigDecimal`.

## Estrutura

```
src/main/java/br/ufc/loja/
  modelo/        Produto, Categoria, ItemPedido, Pedido (records)
  servico/       Estoque, Carrinho, Loja
  persistencia/  ArquivoCsv
  App.java       menu em linha de comando
src/test/java/   18 testes JUnit 5
dados/estoque.csv  estoque de exemplo
```

## Como rodar

Requisito: JDK 21.

```bash
./mvnw package            # compila, roda os testes e gera target/loja-collections-1.0.0.jar
java -jar target/loja-collections-1.0.0.jar dados/estoque.csv
```

O cupom `UFC10` (10%) vem criado para teste. Ao sair (opção 0), o estoque é gravado de volta no CSV.

## Testes

```bash
./mvnw test
```
