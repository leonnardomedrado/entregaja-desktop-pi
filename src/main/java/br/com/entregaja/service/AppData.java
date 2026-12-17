package br.com.entregaja.service;

import br.com.entregaja.dao.ClienteDAO;
import br.com.entregaja.dao.EntregadorDAO;
import br.com.entregaja.dao.PedidoDAO;
import br.com.entregaja.dao.ProdutoDAO;
import br.com.entregaja.dao.UsuarioDAO;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.model.Cliente;
import br.com.entregaja.model.Entregador;
import br.com.entregaja.model.ItemPedido;
import br.com.entregaja.model.Pedido;
import br.com.entregaja.model.Produto;
import br.com.entregaja.model.StatusPedido;
import br.com.entregaja.model.Usuario;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public final class AppData {
    private static final AppData INSTANCE = new AppData();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final EntregadorDAO entregadorDAO = new EntregadorDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    private AppData() { }
    public static AppData getInstance() { return INSTANCE; }

    public Usuario autenticar(String login, char[] senha) {
        try { return usuarioDAO.autenticar(login, senha); }
        catch (SQLException ex) { throw new ErroDeDados("Nao foi possivel autenticar no MySQL. Confira o servico, o banco e as credenciais em db.properties.", ex); }
        finally { if (senha != null) java.util.Arrays.fill(senha, '\0'); }
    }

    public List<Cliente> getClientes() { try { return clienteDAO.listar(); } catch (SQLException ex) { throw falha("consultar clientes", ex); } }
    public List<Produto> getProdutos() { try { return produtoDAO.listar(); } catch (SQLException ex) { throw falha("consultar produtos", ex); } }
    public List<Entregador> getEntregadores() { try { return entregadorDAO.listar(); } catch (SQLException ex) { throw falha("consultar entregadores", ex); } }
    public List<Pedido> getPedidos() { try { return pedidoDAO.listar(); } catch (SQLException ex) { throw falha("consultar pedidos", ex); } }

    public Cliente adicionarCliente(Cliente cliente) { try { clienteDAO.inserir(cliente); return cliente; } catch (SQLException ex) { throw falha("cadastrar cliente", ex); } }
    public void atualizarCliente(Cliente cliente) { try { clienteDAO.atualizar(cliente); } catch (SQLException ex) { throw falha("atualizar cliente", ex); } }
    public Produto adicionarProduto(Produto produto) { try { produtoDAO.inserir(produto); return produto; } catch (SQLException ex) { throw falha("cadastrar produto", ex); } }
    public void atualizarProduto(Produto produto) { try { produtoDAO.atualizar(produto); } catch (SQLException ex) { throw falha("atualizar produto", ex); } }
    public Entregador adicionarEntregador(Entregador entregador) { try { entregadorDAO.inserir(entregador); return entregador; } catch (SQLException ex) { throw falha("cadastrar entregador", ex); } }
    public void atualizarEntregador(Entregador entregador) { try { entregadorDAO.atualizar(entregador); } catch (SQLException ex) { throw falha("atualizar entregador", ex); } }

    public Cliente buscarCliente(Integer id) { return getClientes().stream().filter(c -> c.getIdCliente().equals(id)).findFirst().orElse(null); }
    public Produto buscarProduto(Integer id) { return getProdutos().stream().filter(p -> p.getIdProduto().equals(id)).findFirst().orElse(null); }
    public Entregador buscarEntregador(Integer id) { return getEntregadores().stream().filter(e -> e.getIdEntregador().equals(id)).findFirst().orElse(null); }
    public Pedido buscarPedido(Integer id) { return getPedidos().stream().filter(p -> p.getIdPedido().equals(id)).findFirst().orElse(null); }

    public Pedido criarPedido(Cliente cliente, List<ItemPedido> itens, Entregador entregador, String formaPagamento, String observacoes) {
        if (cliente == null) throw new IllegalArgumentException("Selecione um cliente para o pedido.");
        if (itens == null || itens.isEmpty()) throw new IllegalArgumentException("Adicione pelo menos um produto ao pedido.");
        Pedido pedido = new Pedido(null, cliente, entregador, java.time.LocalDateTime.now(), StatusPedido.PENDENTE);
        for (ItemPedido item : itens) {
            if (item.getQuantidade() == null || item.getQuantidade() <= 0) throw new IllegalArgumentException("A quantidade do produto deve ser maior que zero.");
            pedido.adicionarItem(new ItemPedido(null, item.getProduto(), item.getQuantidade(), item.getPrecoUnitario()));
        }
        pedido.setFormaPagamento(formaPagamento); pedido.setObservacoes(observacoes);
        try { return pedidoDAO.inserir(pedido); } catch (SQLException ex) { throw falha("salvar pedido e itens", ex); }
    }

    public void atualizarStatus(Pedido pedido, StatusPedido novoStatus) {
        if (pedido == null || novoStatus == null) throw new IllegalArgumentException("Pedido ou status invalido.");
        try { pedidoDAO.atualizarStatus(pedido, novoStatus); } catch (SQLException ex) { throw falha("atualizar status do pedido", ex); }
    }

    public int contarPedidosDoCliente(Cliente cliente) {
        if (cliente == null || cliente.getIdCliente() == null) return 0;
        try { return clienteDAO.contarPedidos(cliente.getIdCliente()); } catch (SQLException ex) { throw falha("contar pedidos do cliente", ex); }
    }
    public long contarStatus(StatusPedido status) { return getPedidos().stream().filter(p -> p.getStatus() == status).count(); }
    public BigDecimal faturamentoEntregue() {
        return getPedidos().stream().filter(p -> p.getStatus() == StatusPedido.ENTREGUE)
                .map(Pedido::calcularTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private ErroDeDados falha(String operacao, SQLException ex) {
        return new ErroDeDados("Nao foi possivel " + operacao + ". Verifique a conexao com o MySQL e tente novamente. Detalhe: " + ex.getMessage(), ex);
    }
}
