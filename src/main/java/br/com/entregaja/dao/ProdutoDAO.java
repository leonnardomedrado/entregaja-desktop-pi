package br.com.entregaja.dao;

import br.com.entregaja.infra.ConexaoMySQL;
import br.com.entregaja.model.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {
    public List<Produto> listar() throws SQLException {
        String sql = "SELECT id_produto, nome, preco, descricao, categoria, ativo FROM produto ORDER BY nome";
        List<Produto> lista = new ArrayList<>();
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produto p = new Produto(rs.getInt("id_produto"), rs.getString("nome"), rs.getBigDecimal("preco"), rs.getString("descricao"), rs.getString("categoria"));
                p.setAtivo(rs.getBoolean("ativo")); lista.add(p);
            }
        }
        return lista;
    }

    public void inserir(Produto produto) throws SQLException {
        String sql = "INSERT INTO produto (nome, categoria, preco, descricao, ativo) VALUES (?, ?, ?, ?, 1)";
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, produto); ps.executeUpdate(); try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) produto.setIdProduto(rs.getInt(1)); }
        }
    }

    public void atualizar(Produto produto) throws SQLException {
        String sql = "UPDATE produto SET nome=?, categoria=?, preco=?, descricao=?, ativo=? WHERE id_produto=?";
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, produto); ps.setBoolean(5, produto.isAtivo()); ps.setInt(6, produto.getIdProduto());
            if (ps.executeUpdate() == 0) throw new SQLException("O produto nao foi encontrado para atualizacao.");
        }
    }

    private void preencher(PreparedStatement ps, Produto p) throws SQLException {
        ps.setString(1, p.getNome()); ps.setString(2, p.getCategoria()); ps.setBigDecimal(3, p.getPreco()); ps.setString(4, p.getDescricao());
    }
}
