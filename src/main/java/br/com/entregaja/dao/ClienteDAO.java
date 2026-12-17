package br.com.entregaja.dao;

import br.com.entregaja.infra.ConexaoMySQL;
import br.com.entregaja.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private static final String COLUNAS = "id_cliente, nome, telefone, endereco, email, bairro, cidade, cep, ativo";

    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM cliente ORDER BY nome";
        List<Cliente> lista = new ArrayList<>();
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public void inserir(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nome, telefone, endereco, email, bairro, cidade, cep, ativo) VALUES (?, ?, ?, ?, ?, ?, ?, 1)";
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, cliente); ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) cliente.setIdCliente(keys.getInt(1)); }
        }
    }

    public void atualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nome=?, telefone=?, endereco=?, email=?, bairro=?, cidade=?, cep=?, ativo=? WHERE id_cliente=?";
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, cliente); ps.setBoolean(8, cliente.isAtivo()); ps.setInt(9, cliente.getIdCliente());
            if (ps.executeUpdate() == 0) throw new SQLException("O cliente nao foi encontrado para atualizacao.");
        }
    }

    public int contarPedidos(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedido WHERE id_cliente=?";
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCliente); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    private void preencher(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, cliente.getNome()); ps.setString(2, cliente.getTelefone()); ps.setString(3, cliente.getEndereco());
        ps.setString(4, vazioNulo(cliente.getEmail())); ps.setString(5, cliente.getBairro()); ps.setString(6, cliente.getCidade()); ps.setString(7, vazioNulo(cliente.getCep()));
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(rs.getInt("id_cliente"), rs.getString("nome"), rs.getString("telefone"), rs.getString("endereco"),
                rs.getString("email"), rs.getString("bairro"), rs.getString("cidade"), rs.getString("cep"));
        c.setAtivo(rs.getBoolean("ativo")); return c;
    }
    private String vazioNulo(String valor) { return valor == null || valor.isBlank() ? null : valor; }
}
