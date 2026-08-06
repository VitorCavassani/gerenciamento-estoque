package trabalhoFinal;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Produto {

    private String nome;
    private int codigo;
    private int quantidade;
    private LocalDate dataEntrada;
    private String fornecedor;
    private double precoUnitario;
    private int estoqueMinimo;

    private static DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    public Produto() {
    	this.nome = "";
    	this.codigo = 0;
    	this.quantidade = 0;
    	this.dataEntrada = null;
    	this.fornecedor = "";
    	this.precoUnitario = 0.0;
    	this.estoqueMinimo = 0;
}
    
    public Produto(String nome, int codigo, int quantidade, LocalDate dataEntrada,
                   String fornecedor, double precoUnitario, int estoqueMinimo) {
        this.nome = nome;
        this.codigo = codigo;
        this.quantidade = quantidade;
        this.dataEntrada = dataEntrada;
        this.fornecedor = fornecedor;
        this.precoUnitario = precoUnitario;
        this.estoqueMinimo = estoqueMinimo;
    }



    public String getNome() { 
    	return nome;
    	}
    public void setNome(String nome) {
    	this.nome = nome; 
    	}

    public int getCodigo() {
    	return codigo; 
    	}
    public void setCodigo(int codigo) {
    	this.codigo = codigo; 
    	}

    public int getQuantidade() {
    	return quantidade;
    	}
    public void setQuantidade(int quantidade) {
    	this.quantidade = quantidade; 
    	}

    public LocalDate getDataEntrada() {
    	return dataEntrada; 
    	}
    public void setDataEntrada(LocalDate dataEntrada) {
    	this.dataEntrada = dataEntrada; 
    	}

    public String getFornecedor() { 
    	return fornecedor; 
    	}
    public void setFornecedor(String fornecedor) {
    	this.fornecedor = fornecedor; 
    	}

    public double getPrecoUnitario() { 
    	return precoUnitario; 
    	}
    public void setPrecoUnitario(double precoUnitario) {
    	this.precoUnitario = precoUnitario;
    	}

    public int getEstoqueMinimo() {
    	return estoqueMinimo;
    	}
    public void setEstoqueMinimo(int estoqueMinimo) { 
    	this.estoqueMinimo = estoqueMinimo; 
    	}

    // Auxiliares
    public double getValorTotal() {
        return this.quantidade * this.precoUnitario;
    }

    public String getDataFormatada() {
        return (dataEntrada != null) ? dataEntrada.format(FMT) : "";
    }

    @Override
    public String toString() {
 
        return "Nome: " + nome +
               " | Código: " + codigo +
               " | Qtde: " + quantidade +
               " | Min: " + estoqueMinimo +
               " | Preço: R$ " + String.format("%.2f", precoUnitario) +
               " | Entrada: " + (dataEntrada != null ? dataEntrada.format(FMT) : "-") +
               " | Forn: " + fornecedor;
    }
}
