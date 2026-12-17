package br.com.entregaja.model;

public class Cliente {
    private Integer idCliente;
    private String nome;
    private String telefone;
    private String endereco;
    private String email;
    private String bairro;
    private String cidade;
    private String cep;
    private boolean ativo = true;

    public Cliente() { }

    public Cliente(Integer idCliente, String nome, String telefone, String endereco) {
        this.idCliente = idCliente;
        this.nome = nome;
        this.telefone = telefone;
        this.endereco = endereco;
    }

    public Cliente(Integer idCliente, String nome, String telefone, String endereco,
                   String email, String bairro, String cidade, String cep) {
        this(idCliente, nome, telefone, endereco);
        this.email = email;
        this.bairro = bairro;
        this.cidade = cidade;
        this.cep = cep;
    }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override public String toString() { return nome == null ? "Cliente" : nome; }
}
