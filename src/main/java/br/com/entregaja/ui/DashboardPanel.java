package br.com.entregaja.ui;

import br.com.entregaja.model.Pedido;
import br.com.entregaja.model.StatusPedido;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {
    private final AppData data;
    private final java.util.function.Consumer<String> navegar;
    private final java.util.function.Consumer<Pedido> abrirPedido;
    private final JPanel indicadores = new JPanel(new GridLayout(1, 4, 14, 0));
    private JPanel alertas;
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"PEDIDO", "CLIENTE", "HORÁRIO", "ENTREGADOR", "STATUS"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(model);

    public DashboardPanel(AppData data, java.util.function.Consumer<String> navegar,
                          java.util.function.Consumer<Pedido> abrirPedido) {
        this.data = data; this.navegar = navegar; this.abrirPedido = abrirPedido;
        setLayout(new BorderLayout(0, 18)); setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        montar(); refresh();
    }

    private void montar() {
        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); topActions.setOpaque(false);
        JButton novo = Theme.primaryButton("Novo pedido"); novo.addActionListener(e -> navegar.accept("novoPedido")); topActions.add(novo);
        add(topActions, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16)); center.setOpaque(false);
        indicadores.setOpaque(false); center.add(indicadores, BorderLayout.NORTH);
        JPanel inferior = new JPanel(new GridLayout(1, 2, 16, 0)); inferior.setOpaque(false);
        inferior.add(cartaoPedidos()); inferior.add(cartaoAtencao());
        center.add(inferior, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel cartaoPedidos() {
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 12));
        JPanel header = new JPanel(new BorderLayout()); header.setOpaque(false);
        JLabel titulo = new JLabel("Pedidos recentes"); titulo.setFont(Theme.SECTION); titulo.setForeground(Theme.TEXT);
        JButton ver = Theme.secondaryButton("Ver todos"); ver.addActionListener(e -> navegar.accept("pedidos"));
        header.add(titulo, BorderLayout.WEST); header.add(ver, BorderLayout.EAST); card.add(header, BorderLayout.NORTH);
        Theme.styleTable(tabela); tabela.setPreferredScrollableViewportSize(new Dimension(600, 320));
        tabela.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) abrirSelecionado(); } });
        card.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return card;
    }

    private JPanel cartaoAtencao() {
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 14));
        JLabel titulo = new JLabel("Atenção da operação"); titulo.setFont(Theme.SECTION); titulo.setForeground(Theme.TEXT);
        card.add(titulo, BorderLayout.NORTH);
        alertas = new JPanel(new GridLayout(4, 1, 0, 10)); alertas.setOpaque(false);
        atualizarAlertas();
        card.add(alertas, BorderLayout.CENTER);
        return card;
    }


    private void atualizarAlertas() {
        if (alertas == null) return;
        alertas.removeAll();
        alertas.add(alerta(data.contarStatus(StatusPedido.PENDENTE) + " pedidos", "Aguardando atribuição", new Color(0xFF, 0xF1, 0xD9), Theme.AMBER));
        alertas.add(alerta(data.contarStatus(StatusPedido.EM_ENTREGA) + " entregas", "Em rota neste momento", new Color(0xFA, 0xE9, 0xEC), Theme.DANGER));
        long ativos = data.getClientes().stream().filter(c -> c.isAtivo()).count();
        alertas.add(alerta(ativos + " clientes", "Cadastros ativos", new Color(0xE9, 0xF0, 0xF7), Theme.NAVY));
        alertas.add(alerta("Operação", "Dados persistidos no MySQL", new Color(0xE8, 0xF4, 0xF1), Theme.TEAL));
        alertas.revalidate(); alertas.repaint();
    }

    private JPanel alerta(String numero, String texto, Color fundo, Color cor) {
        JPanel p = new JPanel(new BorderLayout(8, 3)); p.setBackground(fundo);
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel n = new JLabel(numero); n.setFont(new Font("Arial", Font.BOLD, 16)); n.setForeground(cor);
        JLabel t = new JLabel(texto); t.setForeground(Theme.MUTED); t.setFont(Theme.BODY);
        p.add(n, BorderLayout.NORTH); p.add(t, BorderLayout.CENTER); return p;
    }

    private JPanel indicador(String nome, String valor, String detalhe, Color cor) {
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 7));
        JLabel titulo = new JLabel(nome); titulo.setForeground(Theme.MUTED); titulo.setFont(Theme.LABEL);
        JLabel numero = new JLabel(valor); numero.setForeground(Theme.TEXT); numero.setFont(new Font("Arial", Font.BOLD, 28));
        JLabel desc = new JLabel(detalhe); desc.setForeground(cor); desc.setFont(new Font("Arial", Font.BOLD, 12));
        card.add(titulo, BorderLayout.NORTH); card.add(numero, BorderLayout.CENTER); card.add(desc, BorderLayout.SOUTH);
        return card;
    }

    public void refresh() {
        indicadores.removeAll();
        indicadores.add(indicador("Pedidos cadastrados", String.valueOf(data.getPedidos().size()), "↑ operação registrada", Theme.TEAL));
        indicadores.add(indicador("Aguardando", String.valueOf(data.contarStatus(StatusPedido.PENDENTE)), "● pendentes", Theme.AMBER));
        indicadores.add(indicador("Em entrega", String.valueOf(data.contarStatus(StatusPedido.EM_ENTREGA)), "● em rota", Theme.NAVY));
        indicadores.add(indicador("Entregues", String.valueOf(data.contarStatus(StatusPedido.ENTREGUE)), "● concluídos", Theme.SUCCESS));
        indicadores.revalidate(); indicadores.repaint();
        atualizarAlertas();
        model.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        for (Pedido p : data.getPedidos().stream().limit(6).toList()) {
            model.addRow(new Object[]{"#" + p.getIdPedido(), p.getCliente().getNome(), p.getDataPedido().format(fmt),
                p.getEntregador() == null ? "A definir" : p.getEntregador().getNome(), p.getStatus().getDescricao()});
        }
    }

    private void abrirSelecionado() {
        int row = tabela.getSelectedRow(); if (row < 0) return;
        int modelRow = tabela.convertRowIndexToModel(row);
        String id = String.valueOf(model.getValueAt(modelRow, 0)).replace("#", "");
        try { Pedido p = data.buscarPedido(Integer.parseInt(id)); if (p != null) abrirPedido.accept(p); }
        catch (NumberFormatException ignored) { }
    }
}
