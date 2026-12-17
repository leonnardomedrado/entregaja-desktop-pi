package br.com.entregaja.model;

public class Usuario {
    private Integer idUsuario;
    private String nome;
    private String login;
    private String senhaHash;
    private TipoUsuario tipo;

    public Usuario() { }

    public Usuario(Integer idUsuario, String nome, String login, String senhaHash, TipoUsuario tipo) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.login = login;
        this.senhaHash = senhaHash;
        this.tipo = tipo;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public TipoUsuario getTipo() { return tipo; }
    public void setTipo(TipoUsuario tipo) { this.tipo = tipo; }
}
