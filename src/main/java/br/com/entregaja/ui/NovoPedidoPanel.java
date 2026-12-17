package br.com.entregaja.ui;

import br.com.entregaja.model.Cliente;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.model.Entregador;
import br.com.entregaja.model.ItemPedido;
import br.com.entregaja.model.Pedido;
import br.com.entregaja.model.Produto;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class NovoPedidoPanel extends JPanel {
    private final AppData data;
    private final Runnable aoSalvar;
    private final java.util.function.Consumer<Pedido> abrirPedido;
    private final JComboBox<Cliente> cliente = new JComboBox<>();
    private final JComboBox<Produto> produto = new JComboBox<>();
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JComboBox<String> pagamento = new JComboBox<>(new String[]{"Dinheiro", "Cartão", "PIX"});
    private final JComboBox<Object> entregador = new JComboBox<>();
    private final JTextArea observacoes = new JTextArea(3, 20);
    private final List<ItemPedido> itens = new ArrayList<>();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"PRODUTO", "QTD.", "VALOR", "SUBTOTAL"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(model);
    private final JLabel subtotalLabel = new JLabel("R$ 0,00");
    private final JLabel totalLabel = new JLabel("R$ 5,00");
    private final BigDecimal taxaEntrega = new BigDecimal("5.00");

    public NovoPedidoPanel(AppData data, Runnable aoSalvar, java.util.function.Consumer<Pedido> abrirPedido) {
        this.data = data; this.aoSalvar = aoSalvar; this.abrirPedido = abrirPedido;
        setLayout(new BorderLayout()); setBackground(Theme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        montar(); refresh();
    }

    private void montar() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0)); grid.setOpaque(false);
        JPanel esquerda = Theme.card(); esquerda.setLayout(new BorderLayout(0, 12));
        JPanel clienteBox = new JPanel(new BorderLayout(0, 5)); clienteBox.setOpaque(false);
        clienteBox.add(label("1. Dados do pedido"), BorderLayout.NORTH);
        cliente.setFont(Theme.BODY); Theme.accessible(cliente, "Selecionar cliente", "Escolha o cliente que está realizando o pedido.");
        clienteBox.add(cliente, BorderLayout.CENTER); esquerda.add(clienteBox, BorderLayout.NORTH);
        JPanel itensBox = new JPanel(new BorderLayout(0, 9)); itensBox.setOpaque(false);
        itensBox.add(label("2. Itens do pedido"), BorderLayout.NORTH);
        JPanel add = new JPanel(new GridLayout(2, 1, 0, 6)); add.setOpaque(false);
        produto.setPreferredSize(new java.awt.Dimension(250, 38)); quantidade.setPreferredSize(new java.awt.Dimension(65, 36));
        Theme.accessible(produto, "Selecionar produto", "Escolha o produto que será adicionado ao pedido.");
        JPanel produtoRow = new JPanel(new BorderLayout(8, 0)); produtoRow.setOpaque(false);
        produtoRow.add(new JLabel("Produto:"), BorderLayout.WEST); produtoRow.add(produto, BorderLayout.CENTER);
        JPanel quantidadeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); quantidadeRow.setOpaque(false);
        JButton adicionar = Theme.primaryButton("Adicionar"); adicionar.addActionListener(e -> adicionarItem());
        quantidadeRow.add(new JLabel("Quantidade:")); quantidadeRow.add(quantidade); quantidadeRow.add(adicionar);
        add.add(produtoRow); add.add(quantidadeRow);
        Theme.styleTable(tabela); tabela.setRowHeight(34);
        JButton remover = Theme.secondaryButton("Remover item"); remover.addActionListener(e -> removerItem());
        JPanel itemBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); itemBottom.setOpaque(false); itemBottom.add(remover);
        JPanel content = new JPanel(new BorderLayout(0, 8)); content.setOpaque(false); content.add(add, BorderLayout.NORTH); content.add(new JScrollPane(tabela), BorderLayout.CENTER); content.add(itemBottom, BorderLayout.SOUTH);
        itensBox.add(content, BorderLayout.CENTER); esquerda.add(itensBox, BorderLayout.CENTER);
        JPanel obs = new JPanel(new BorderLayout(0, 4)); obs.setOpaque(false); obs.add(label("Observações"), BorderLayout.NORTH);
        observacoes.setLineWrap(true); observacoes.setWrapStyleWord(true); observacoes.setFont(Theme.BODY); observacoes.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true), BorderFactory.createEmptyBorder(7, 8, 7, 8)));
        Theme.accessible(observacoes, "Observações do pedido", "Informações adicionais para a entrega.");
        obs.add(new JScrollPane(observacoes), BorderLayout.CENTER); esquerda.add(obs, BorderLayout.SOUTH);

        JPanel direita = Theme.card(); direita.setLayout(new BorderLayout(0, 14));
        direita.add(label("Resumo e entrega"), BorderLayout.NORTH);
        JPanel summary = new JPanel(new GridLayout(0, 1, 0, 9)); summary.setOpaque(false);
        summary.add(linhaResumo("Subtotal", subtotalLabel)); summary.add(linhaResumo("Taxa de entrega", new JLabel(Theme.money(taxaEntrega))));
        totalLabel.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24)); totalLabel.setForeground(Theme.NAVY);
        summary.add(linhaResumo("Total", totalLabel));
        summary.add(label("Entregador")); entregador.setFont(Theme.BODY); Theme.accessible(entregador, "Entregador", "Atribua um entregador disponível ou deixe o pedido sem atribuição."); summary.add(entregador);
        summary.add(label("Forma de pagamento")); pagamento.setFont(Theme.BODY); summary.add(pagamento);
        direita.add(summary, BorderLayout.CENTER);
        JPanel actions = new JPanel(new GridLayout(0, 1, 0, 8)); actions.setOpaque(false);
        JButton salvar = Theme.primaryButton("Salvar pedido"); salvar.addActionListener(e -> salvarPedido());
        JButton cancelar = Theme.secondaryButton("Cancelar"); cancelar.addActionListener(e -> { limpar(); aoSalvar.run(); });
        actions.add(salvar); actions.add(cancelar); direita.add(actions, BorderLayout.SOUTH);
        grid.add(esquerda); grid.add(direita); add(grid, BorderLayout.CENTER);
    }

    private JLabel label(String text) { JLabel l = new JLabel(text); l.setFont(Theme.LABEL); l.setForeground(Theme.TEXT); return l; }
    private JPanel linhaResumo(String name, JLabel value) {
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false);
        JLabel n = new JLabel(name); n.setForeground(Theme.MUTED); p.add(n, BorderLayout.WEST); p.add(value, BorderLayout.EAST); return p;
    }

    public void refresh() {
        Cliente selectedCliente = (Cliente) cliente.getSelectedItem();
        Produto selectedProduto = (Produto) produto.getSelectedItem();
        cliente.removeAllItems(); data.getClientes().stream().filter(Cliente::isAtivo).forEach(cliente::addItem);
        produto.removeAllItems(); data.getProdutos().stream().filter(Produto::isAtivo).forEach(produto::addItem);
        if (selectedCliente != null) cliente.setSelectedItem(selectedCliente);
        if (selectedProduto != null) produto.setSelectedItem(selectedProduto);
        entregador.removeAllItems(); entregador.addItem("A definir");
        data.getEntregadores().stream().filter(Entregador::isDisponivel).forEach(entregador::addItem);
        atualizarResumo();
    }

    private void adicionarItem() {
        Produto p = (Produto) produto.getSelectedItem();
        if (p == null) { JOptionPane.showMessageDialog(this, "Cadastre ou ative um produto antes de adicioná-lo.", "Produto não disponível", JOptionPane.WARNING_MESSAGE); return; }
        int qtd = (Integer) quantidade.getValue();
        itens.add(new ItemPedido(null, p, qtd, p.getPreco()));
        atualizarTabela(); quantidade.setValue(1);
    }

    private void removerItem() {
        int row = tabela.getSelectedRow(); if (row < 0) { JOptionPane.showMessageDialog(this, "Selecione um item para remover.", "Atenção", JOptionPane.INFORMATION_MESSAGE); return; }
        itens.remove(tabela.convertRowIndexToModel(row)); atualizarTabela();
    }

    private void atualizarTabela() {
        model.setRowCount(0);
        for (ItemPedido item : itens) model.addRow(new Object[]{item.getProduto().getNome(), item.getQuantidade(), Theme.money(item.getPrecoUnitario()), Theme.money(item.getSubtotal())});
        atualizarResumo();
    }

    private void atualizarResumo() {
        BigDecimal subtotal = itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        subtotalLabel.setText(Theme.money(subtotal)); totalLabel.setText(Theme.money(subtotal.add(taxaEntrega)));
    }

    private void salvarPedido() {
        Cliente c = (Cliente) cliente.getSelectedItem();
        Object option = entregador.getSelectedItem();
        Entregador e = option instanceof Entregador ? (Entregador) option : null;
        try {
            Pedido pedido = data.criarPedido(c, itens, e, String.valueOf(pagamento.getSelectedItem()), observacoes.getText().trim());
            JOptionPane.showMessageDialog(this, "Pedido #" + pedido.getIdPedido() + " salvo com sucesso!\nTotal: " + Theme.money(pedido.calcularTotal()),
                    "Pedido criado", JOptionPane.INFORMATION_MESSAGE);
            limpar(); abrirPedido.accept(pedido);
        } catch (ErroDeDados ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao gravar pedido", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Não foi possível salvar o pedido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpar() { itens.clear(); observacoes.setText(""); atualizarTabela(); if (cliente.getItemCount() > 0) cliente.setSelectedIndex(0); refresh(); }
}
