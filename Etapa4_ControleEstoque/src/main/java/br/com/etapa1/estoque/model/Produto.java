package br.com.etapa1.estoque.model;

public class Produto {
    private int id;
    private String nome, descricao, categoria, fornecedor;
    private double preco;
    private int quantidade;

    public Produto(int id, String nome, String descricao, double preco, int quantidade, String categoria, String fornecedor) {
        this.id=id; this.nome=nome; this.descricao=descricao; this.preco=preco;
        this.quantidade=quantidade; this.categoria=categoria; this.fornecedor=fornecedor;
    }
    public int getId(){return id;} public void setId(int v){id=v;}
    public String getNome(){return nome;} public void setNome(String v){nome=v;}
    public String getDescricao(){return descricao;} public void setDescricao(String v){descricao=v;}
    public double getPreco(){return preco;} public void setPreco(double v){preco=v;}
    public int getQuantidade(){return quantidade;} public void setQuantidade(int v){quantidade=v;}
    public String getCategoria(){return categoria;} public void setCategoria(String v){categoria=v;}
    public String getFornecedor(){return fornecedor;} public void setFornecedor(String v){fornecedor=v;}
}
