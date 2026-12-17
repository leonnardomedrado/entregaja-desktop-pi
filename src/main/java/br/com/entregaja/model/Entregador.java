package br.com.entregaja.model;

public class Entregador {
    private Integer idEntregador;
    private String nome;
    private String telefone;
    private Usuario usuario;
    private boolean disponivel = true;
    private int totalEntregas;

    public Entregador() { }
    public Entregador(Integer idEntregador, String nome, String telefone, Usuario usuario) {
        this.idEntregador = idEntregador;
        this.nome = nome;
        this.telefone = telefone;
        this.usuario = usuario;
    }
    public Entregador(Integer idEntregador, String nome, String telefone, boolean disponivel, int totalEntregas) {
        this(idEntregador, nome, telefone, null);
        this.disponivel = disponivel;
        this.totalEntregas = totalEntregas;
    }
    public Integer getIdEntregador() { return idEntregador; }
    public void setIdEntregador(Integer idEntregador) { this.idEntregador = idEntregador; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
    public int getTotalEntregas() { return totalEntregas; }
    public void setTotalEntregas(int totalEntregas) { this.totalEntregas = totalEntregas; }
    @Override public String toString() { return nome; }
}
