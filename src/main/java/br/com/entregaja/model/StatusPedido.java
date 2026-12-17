package br.com.entregaja.model;

public enum StatusPedido {
    PENDENTE("Pendente"),
    EM_ENTREGA("Em entrega"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado");

    private final String descricao;
    StatusPedido(String descricao) { this.descricao = descricao; }
    public String getDescricao() { return descricao; }
    @Override public String toString() { return descricao; }
}
