package br.com.entregaja.dao;

import br.com.entregaja.infra.ConexaoMySQL;
import br.com.entregaja.model.Entregador;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EntregadorDAO {
    public List<Entregador> listar() throws SQLException {
        String sql = "SELECT id_entregador, nome, telefone, disponivel, total_entregas FROM entregador ORDER BY nome";
        List<Entregador> lista = new ArrayList<>();
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Entregador(rs.getInt("id_entregador"), rs.getString("nome"), rs.getString("telefone"), rs.getBoolean("disponivel"), rs.getInt("total_entregas")));
        }
        return lista;
    }

    public void inserir(Entregador entregador) throws SQLException {
        String sql = "INSERT INTO entregador (nome, telefone, disponivel, total_entregas, ativo) VALUES (?, ?, ?, ?, 1)";
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entregador.getNome()); ps.setString(2, entregador.getTelefone());
            ps.setBoolean(3, entregador.isDisponivel()); ps.setInt(4, entregador.getTotalEntregas()); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) entregador.setIdEntregador(rs.getInt(1)); }
        }
    }

    public void atualizar(Entregador entregador) throws SQLException {
        String sql = "UPDATE entregador SET nome=?, telefone=?, disponivel=?, total_entregas=? WHERE id_entregador=?";
        try (Connection c = ConexaoMySQL.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, entregador.getNome()); ps.setString(2, entregador.getTelefone()); ps.setBoolean(3, entregador.isDisponivel());
            ps.setInt(4, entregador.getTotalEntregas()); ps.setInt(5, entregador.getIdEntregador());
            if (ps.executeUpdate() == 0) throw new SQLException("O entregador nao foi encontrado para atualizacao.");
        }
    }
}
