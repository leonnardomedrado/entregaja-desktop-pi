package br.com.entregaja.dao;

import br.com.entregaja.infra.ConexaoMySQL;
import br.com.entregaja.model.Cliente;
import br.com.entregaja.model.Entregador;
import br.com.entregaja.model.ItemPedido;
import br.com.entregaja.model.Pedido;
import br.com.entregaja.model.Produto;
import br.com.entregaja.model.StatusPedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {
    public List<Pedido> listar() throws SQLException {
        String sql = "SELECT p.id_pedido, p.data_pedido, p.status, p.forma_pagamento, p.observacoes, p.taxa_entrega, "
                + "c.id_cliente, c.nome AS cliente_nome, c.telefone, c.endereco, c.email, c.bairro, c.cidade, c.cep, c.ativo AS cliente_ativo, "
                + "e.id_entregador, e.nome AS entregador_nome, e.telefone AS entregador_telefone, e.disponivel, e.total_entregas "
                + "FROM pedido p JOIN cliente c ON c.id_cliente=p.id_cliente "
                + "LEFT JOIN entregador e ON e.id_entregador=p.id_entregador ORDER BY p.data_pedido DESC, p.id_pedido DESC";
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("cliente_nome"), rs.getString("telefone"), rs.getString("endereco"),
                        rs.getString("email"), rs.getString("bairro"), rs.getString("cidade"), rs.getString("cep"));
                cliente.setAtivo(rs.getBoolean("cliente_ativo"));
                Entregador entregador = null;
                int idEntregador = rs.getInt("id_entregador");
                if (!rs.wasNull()) entregador = new Entregador(idEntregador, rs.getString("entregador_nome"), rs.getString("entregador_telefone"), rs.getBoolean("disponivel"), rs.getInt("total_entregas"));
                Pedido pedido = new Pedido(rs.getInt("id_pedido"), cliente, entregador,
                        rs.getTimestamp("data_pedido").toLocalDateTime(), StatusPedido.valueOf(rs.getString("status")));
                pedido.setFormaPagamento(rs.getString("forma_pagamento")); pedido.setObservacoes(rs.getString("observacoes"));
                pedido.setTaxaEntrega(rs.getBigDecimal("taxa_entrega")); pedidos.add(pedido);
            }
            for (Pedido pedido : pedidos) carregarItens(conn, pedido);
        }
        return pedidos;
    }

    private void carregarItens(Connection conn, Pedido pedido) throws SQLException {
        String sql = "SELECT i.id_item, i.quantidade, i.preco_unitario, pr.id_produto, pr.nome, pr.preco, pr.descricao, pr.categoria, pr.ativo "
                + "FROM item_pedido i JOIN produto pr ON pr.id_produto=i.id_produto WHERE i.id_pedido=? ORDER BY i.id_item";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pedido.getIdPedido());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produto produto = new Produto(rs.getInt("id_produto"), rs.getString("nome"), rs.getBigDecimal("preco"), rs.getString("descricao"), rs.getString("categoria"));
                    produto.setAtivo(rs.getBoolean("ativo"));
                    pedido.adicionarItem(new ItemPedido(rs.getInt("id_item"), produto, rs.getInt("quantidade"), rs.getBigDecimal("preco_unitario")));
                }
            }
        }
    }

    public Pedido inserir(Pedido pedido) throws SQLException {
        String sqlPedido = "INSERT INTO pedido (id_cliente, id_entregador, data_pedido, status, forma_pagamento, observacoes, taxa_entrega) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlItem = "INSERT INTO item_pedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexaoMySQL.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pedido.getCliente().getIdCliente());
                    if (pedido.getEntregador() == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, pedido.getEntregador().getIdEntregador());
                    ps.setTimestamp(3, java.sql.Timestamp.valueOf(pedido.getDataPedido())); ps.setString(4, pedido.getStatus().name());
                    ps.setString(5, pedido.getFormaPagamento()); ps.setString(6, pedido.getObservacoes()); ps.setBigDecimal(7, pedido.getTaxaEntrega());
                    ps.executeUpdate(); try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) pedido.setIdPedido(keys.getInt(1)); }
                }
                try (PreparedStatement psItem = conn.prepareStatement(sqlItem, Statement.RETURN_GENERATED_KEYS)) {
                    for (ItemPedido item : pedido.getItens()) {
                        psItem.setInt(1, pedido.getIdPedido()); psItem.setInt(2, item.getProduto().getIdProduto());
                        psItem.setInt(3, item.getQuantidade()); psItem.setBigDecimal(4, item.getPrecoUnitario()); psItem.executeUpdate();
                        try (ResultSet keys = psItem.getGeneratedKeys()) { if (keys.next()) item.setIdItem(keys.getInt(1)); }
                    }
                }
                if (pedido.getEntregador() != null) {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE entregador SET disponivel=0 WHERE id_entregador=?")) {
                        ps.setInt(1, pedido.getEntregador().getIdEntregador()); ps.executeUpdate();
                    }
                    pedido.getEntregador().setDisponivel(false);
                }
                conn.commit(); return pedido;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback(); throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void atualizarStatus(Pedido pedido, StatusPedido novoStatus) throws SQLException {
        String sql = "UPDATE pedido SET status=? WHERE id_pedido=?";
        try (Connection conn = ConexaoMySQL.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, novoStatus.name()); ps.setInt(2, pedido.getIdPedido());
                    if (ps.executeUpdate() == 0) throw new SQLException("Pedido nao encontrado para atualizacao.");
                }
                if (pedido.getEntregador() != null) {
                    boolean disponivel = novoStatus == StatusPedido.ENTREGUE || novoStatus == StatusPedido.CANCELADO;
                    String updateDriver = "UPDATE entregador SET disponivel=?, total_entregas=total_entregas+? WHERE id_entregador=?";
                    try (PreparedStatement ps = conn.prepareStatement(updateDriver)) {
                        ps.setBoolean(1, disponivel);
                        ps.setInt(2, novoStatus == StatusPedido.ENTREGUE && pedido.getStatus() != StatusPedido.ENTREGUE ? 1 : 0);
                        ps.setInt(3, pedido.getEntregador().getIdEntregador()); ps.executeUpdate();
                    }
                    pedido.getEntregador().setDisponivel(disponivel);
                    if (novoStatus == StatusPedido.ENTREGUE && pedido.getStatus() != StatusPedido.ENTREGUE)
                        pedido.getEntregador().setTotalEntregas(pedido.getEntregador().getTotalEntregas() + 1);
                }
                conn.commit(); pedido.setStatus(novoStatus);
            } catch (SQLException | RuntimeException ex) { conn.rollback(); throw ex; }
            finally { conn.setAutoCommit(true); }
        }
    }
}
