package br.com.entregaja.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private Integer idPedido;
    private Cliente cliente;
    private Entregador entregador;
    private LocalDateTime dataPedido;
    private StatusPedido status;
    private String formaPagamento;
    private String observacoes;
    private BigDecimal taxaEntrega = new BigDecimal("5.00");
    private final List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {
        this.dataPedido = LocalDateTime.now();
        this.status = StatusPedido.PENDENTE;
    }
    public Pedido(Integer idPedido, Cliente cliente, Entregador entregador,
                  LocalDateTime dataPedido, StatusPedido status) {
        this.idPedido = idPedido;
        this.cliente = cliente;
        this.entregador = entregador;
        this.dataPedido = dataPedido;
        this.status = status;
    }
    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Entregador getEntregador() { return entregador; }
    public void setEntregador(Entregador entregador) { this.entregador = entregador; }
    public LocalDateTime getDataPedido() { return dataPedido; }
    public void setDataPedido(LocalDateTime dataPedido) { this.dataPedido = dataPedido; }
    public StatusPedido getStatus() { return status; }
    public void setStatus(StatusPedido status) { this.status = status; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public BigDecimal getTaxaEntrega() { return taxaEntrega; }
    public void setTaxaEntrega(BigDecimal taxaEntrega) { this.taxaEntrega = taxaEntrega; }
    public List<ItemPedido> getItens() { return itens; }
    public void adicionarItem(ItemPedido item) {
        if (item == null) throw new IllegalArgumentException("O item do pedido não pode ser nulo.");
        itens.add(item);
    }
    public BigDecimal calcularSubtotal() {
        return itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal calcularTotal() { return calcularSubtotal().add(taxaEntrega == null ? BigDecimal.ZERO : taxaEntrega); }
}
