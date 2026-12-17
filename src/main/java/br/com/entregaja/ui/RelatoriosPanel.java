package br.com.entregaja.ui;

import br.com.entregaja.model.StatusPedido;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class RelatoriosPanel extends JPanel {
    private final AppData data;
    private final JPanel cards = new JPanel(new GridLayout(2, 2, 14, 14));
    public RelatoriosPanel(AppData data) {
        this.data = data; setLayout(new BorderLayout()); setBackground(Theme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        cards.setOpaque(false); add(cards, BorderLayout.NORTH); refresh();
    }
    public void refresh() {
        cards.removeAll();
        cards.add(indicador("Total de pedidos", String.valueOf(data.getPedidos().size()), "Pedidos armazenados no banco de dados"));
        cards.add(indicador("Entregas concluídas", String.valueOf(data.contarStatus(StatusPedido.ENTREGUE)), "Pedidos com status Entregue"));
        cards.add(indicador("Pedidos em aberto", String.valueOf(data.contarStatus(StatusPedido.PENDENTE) + data.contarStatus(StatusPedido.EM_ENTREGA)), "Pendentes ou em rota"));
        cards.add(indicador("Valor entregue", Theme.money(data.faturamentoEntregue()), "Soma dos pedidos concluídos"));
        cards.revalidate(); cards.repaint();
    }
    private JPanel indicador(String titulo, String valor, String descricao) {
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 9));
        JLabel t = new JLabel(titulo); t.setForeground(Theme.MUTED); t.setFont(Theme.LABEL);
        JLabel v = new JLabel(valor); v.setForeground(Theme.NAVY); v.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 27));
        JLabel d = new JLabel(descricao); d.setForeground(Theme.MUTED);
        card.add(t, BorderLayout.NORTH); card.add(v, BorderLayout.CENTER); card.add(d, BorderLayout.SOUTH); return card;
    }
}
