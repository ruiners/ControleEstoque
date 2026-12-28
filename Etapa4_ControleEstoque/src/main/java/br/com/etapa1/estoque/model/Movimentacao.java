
package br.com.etapa1.estoque.model;
import java.time.LocalDateTime; import java.time.format.DateTimeFormatter;
public class Movimentacao {
 private final String produto,tipo,observacao,dataFormatada; private final int quantidade;
 public Movimentacao(String produto,String tipo,int quantidade,String observacao){this(produto,tipo,quantidade,observacao,LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));}
 public Movimentacao(String produto,String tipo,int quantidade,String observacao,String data){this.produto=produto;this.tipo=tipo;this.quantidade=quantidade;this.observacao=observacao;this.dataFormatada=data;}
 public String getProduto(){return produto;} public String getTipo(){return tipo;} public int getQuantidade(){return quantidade;} public String getObservacao(){return observacao;} public String getDataFormatada(){return dataFormatada;}
}
