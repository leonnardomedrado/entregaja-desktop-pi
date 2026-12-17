package br.com.entregaja.infra;

public class ErroDeDados extends RuntimeException {
    public ErroDeDados(String mensagem, Throwable causa) { super(mensagem, causa); }
    public ErroDeDados(String mensagem) { super(mensagem); }
}
