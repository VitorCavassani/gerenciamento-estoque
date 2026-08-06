package trabalhoFinal;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Movimentacao {

    private int codigoProduto;
    private String tipo;      // "ENTRADA" ou "SAIDA"
    private int quantidade;
    private LocalDate data;

    private static DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Movimentacao(int codigoProduto, String tipo, int quantidade, LocalDate data) {
        this.codigoProduto = codigoProduto;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.data = data;
    }


    public int getCodigoProduto() { return codigoProduto; }
    public String getTipo() { return tipo; }
    public int getQuantidade() { return quantidade; }
    public LocalDate getData() { return data; }

    public String getDataFormatada() {
        return (data != null) ? data.format(FMT) : "";
    }

    @Override
    public String toString() {
        return "Produto: " + codigoProduto +
               " | Tipo: " + tipo +
               " | Qtde: " + quantidade +
               " | Data: " + (data != null ? data.format(FMT) : "-");
    }
}
