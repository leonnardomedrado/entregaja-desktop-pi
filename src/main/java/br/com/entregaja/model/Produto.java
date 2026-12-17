package br.com.entregaja.model;

import java.math.BigDecimal;

public class Produto {
    private Integer idProduto;
    private String nome;
    private BigDecimal preco;
    private String descricao;
    private String categoria;
    private boolean ativo = true;

    public Produto() { }
    public Produto(Integer idProduto, String nome, BigDecimal preco, String descricao) {
        this.idProduto = idProduto;
        this.nome = nome;
        this.preco = preco;
        this.descricao = descricao;
    }
    public Produto(Integer idProduto, String nome, BigDecimal preco, String descricao, String categoria) {
        this(idProduto, nome, preco, descricao);
        this.categoria = categoria;
    }
    public Integer getIdProduto() { return idProduto; }
    public void setIdProduto(Integer idProduto) { this.idProduto = idProduto; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    @Override public String toString() {
        java.text.NumberFormat formato = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("pt", "BR"));
        return nome + " — " + formato.format(preco == null ? BigDecimal.ZERO : preco);
    }
}
