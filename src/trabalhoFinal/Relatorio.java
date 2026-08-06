package trabalhoFinal;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.time.LocalDate;

public class Relatorio {

    private static DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void gerarRelatorioSemanal(List<Produto> produtos, List<Movimentacao> movs) {
        System.out.println("\n===== RELATÓRIO SEMANAL =====");

        LocalDate hoje = LocalDate.now();
        LocalDate semana = hoje.minusDays(7);

        System.out.println("\n-- Movimentações da semana --");
        boolean encontrou = false;
        for (Movimentacao m : movs) {
            if (m.getData() != null && !m.getData().isBefore(semana)) {
                System.out.println(m);
                encontrou = true;
            }
        }
        if (!encontrou) System.out.println("Nenhuma movimentação registrada nesta semana.");

        System.out.println("\n-- Estoque Atual --");
        for (Produto p : produtos) {
            System.out.println(
                "Código: " + p.getCodigo() +
                " | Nome: " + p.getNome() +
                " | Estoque: " + p.getQuantidade() +
                " | Mínimo: " + p.getEstoqueMinimo() +
                " | Valor: R$ " + String.format("%.2f", p.getValorTotal()) +
                " | Entrada: " + (p.getDataEntrada() != null ? p.getDataEntrada().format(FMT) : "-")
            );
        }
    }


    public static void listarProdutos(List<Produto> produtos) {
        System.out.println("\n===== LISTA DE PRODUTOS =====");
        for (Produto p : produtos) {
            System.out.println(
                "Código: " + p.getCodigo() +
                " | Nome: " + p.getNome() +
                " | Qtde: " + p.getQuantidade() +
                " | Min: " + p.getEstoqueMinimo() +
                " | Preço: R$ " + String.format("%.2f", p.getPrecoUnitario()) +
                " | Entrada: " + (p.getDataEntrada() != null ? p.getDataEntrada().format(FMT) : "-")
            );
        }
    }

    public static void listarMovimentacoes(List<Movimentacao> movs) {
        System.out.println("\n===== MOVIMENTAÇÕES =====");
        for (Movimentacao m : movs) {
            System.out.println(
                "Produto: " + m.getCodigoProduto() +
                " | Tipo: " + m.getTipo() +
                " | Qtde: " + m.getQuantidade() +
                " | Data: " + (m.getData() != null ? m.getData().format(FMT) : "-")
            );
        }
    }

    public static void produtosAbaixoDoMinimo(List<Produto> produtos) {
        System.out.println("\n===== PRODUTOS ABAIXO DO ESTOQUE MÍNIMO =====");
        boolean achou = false;
        for (Produto p : produtos) {
            if (p.getQuantidade() <= p.getEstoqueMinimo()) {
                System.out.println(
                    "Código: " + p.getCodigo() +
                    " | Nome: " + p.getNome() +
                    " | Qtde: " + p.getQuantidade() +
                    " | Mínimo: " + p.getEstoqueMinimo()
                );
                achou = true;
            }
        }
        if (!achou) System.out.println("Nenhum produto com estoque crítico.");
    }
}
