package br.com.entregaja.ui;

import br.com.entregaja.model.Pedido;
import br.com.entregaja.model.StatusPedido;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class PedidosPanel extends JPanel {
    private final AppData data;
    private final java.util.function.Consumer<String> navegar;
    private final java.util.function.Consumer<Pedido> abrirPedido;
    private final JTextField pesquisa = new JTextField(22);
    private final JComboBox<String> filtroStatus = new JComboBox<>(new String[]{"Todos os status", "Pendente", "Em entrega", "Entregue", "Cancelado"});
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"PEDIDO", "CLIENTE", "DATA / HORA", "ENTREGADOR", "TOTAL", "STATUS"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(model);

    public PedidosPanel(AppData data, java.util.function.Consumer<String> navegar, java.util.function.Consumer<Pedido> abrirPedido) {
        this.data = data; this.navegar = navegar; this.abrirPedido = abrirPedido;
        setLayout(new BorderLayout()); setBackground(Theme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 14));
        JPanel toolbar = new JPanel(new BorderLayout(10, 0)); toolbar.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); left.setOpaque(false);
        Theme.configureField(pesquisa, "Pesquisar por número do pedido ou cliente");
        left.add(new JLabel("Pesquisar:")); left.add(pesquisa); left.add(new JLabel("Status:")); left.add(filtroStatus);
        JButton filtrar = Theme.secondaryButton("Filtrar"); filtrar.addActionListener(e -> refresh()); left.add(filtrar);
        JButton novo = Theme.primaryButton("Novo pedido"); novo.addActionListener(e -> navegar.accept("novoPedido"));
        toolbar.add(left, BorderLayout.WEST); toolbar.add(novo, BorderLayout.EAST); card.add(toolbar, BorderLayout.NORTH);
        Theme.styleTable(tabela); card.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JLabel rodape = new JLabel("Dê duplo clique em um pedido para acompanhar a entrega e atualizar o status."); rodape.setForeground(Theme.MUTED); card.add(rodape, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
        pesquisa.getDocument().addDocumentListener(new DocumentListener() { public void insertUpdate(DocumentEvent e) { refresh(); } public void removeUpdate(DocumentEvent e) { refresh(); } public void changedUpdate(DocumentEvent e) { refresh(); } });
        filtroStatus.addActionListener(e -> refresh());
        tabela.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) abrirSelecionado(); } });
        refresh();
    }

    public void refresh() {
        String termo = pesquisa.getText().trim().toLowerCase(Locale.ROOT); String status = String.valueOf(filtroStatus.getSelectedItem());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm"); model.setRowCount(0);
        for (Pedido p : data.getPedidos()) {
            String id = "#" + p.getIdPedido(); String cliente = p.getCliente().getNome();
            if (!(id + " " + cliente).toLowerCase(Locale.ROOT).contains(termo)) continue;
            if (!status.equals("Todos os status") && !p.getStatus().getDescricao().equals(status)) continue;
            model.addRow(new Object[]{id, cliente, p.getDataPedido().format(fmt), p.getEntregador() == null ? "A definir" : p.getEntregador().getNome(), Theme.money(p.calcularTotal()), p.getStatus().getDescricao()});
        }
    }

    private void abrirSelecionado() {
        int row = tabela.getSelectedRow(); if (row < 0) return;
        String value = String.valueOf(model.getValueAt(tabela.convertRowIndexToModel(row), 0)).replace("#", "");
        try { Pedido p = data.buscarPedido(Integer.parseInt(value)); if (p != null) abrirPedido.accept(p); }
        catch (NumberFormatException ignored) { }
    }
}
