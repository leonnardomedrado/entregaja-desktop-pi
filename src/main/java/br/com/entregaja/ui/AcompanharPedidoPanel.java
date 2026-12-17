package br.com.entregaja.ui;

import br.com.entregaja.model.Pedido;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.model.StatusPedido;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class AcompanharPedidoPanel extends JPanel {
    private final AppData data;
    private final Runnable voltar;
    private Pedido pedidoAtual;
    private final JLabel numero = new JLabel("Pedido #—");
    private final JLabel cliente = new JLabel("—");
    private final JLabel telefone = new JLabel("—");
    private final JLabel endereco = new JLabel("—");
    private final JLabel dataPedido = new JLabel("—");
    private final JLabel total = new JLabel("—");
    private final JLabel entregador = new JLabel("—");
    private final JLabel statusAtual = new JLabel("—");
    private final JPanel timeline = new JPanel(new GridLayout(0, 1, 0, 9));
    private final JComboBox<StatusPedido> novoStatus = new JComboBox<>(StatusPedido.values());

    public AcompanharPedidoPanel(AppData data, Runnable voltar) {
        this.data = data; this.voltar = voltar;
        setLayout(new BorderLayout()); setBackground(Theme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        montar();
    }

    private void montar() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0)); grid.setOpaque(false);
        JPanel esquerda = Theme.card(); esquerda.setLayout(new BorderLayout(0, 15));
        JPanel orderHeader = new JPanel(new BorderLayout()); orderHeader.setOpaque(false);
        numero.setFont(Theme.SECTION); numero.setForeground(Theme.TEXT);
        orderHeader.add(numero, BorderLayout.WEST); orderHeader.add(statusAtual, BorderLayout.EAST);
        esquerda.add(orderHeader, BorderLayout.NORTH);
        JPanel info = new JPanel(new GridLayout(0, 2, 10, 8)); info.setOpaque(false);
        info.add(label("Cliente")); info.add(cliente);
        info.add(label("Telefone")); info.add(telefone);
        info.add(label("Endereço de entrega")); info.add(endereco);
        info.add(label("Criado em")); info.add(dataPedido);
        info.add(label("Total do pedido")); info.add(total);
        esquerda.add(info, BorderLayout.CENTER);
        JPanel timelineBox = new JPanel(new BorderLayout(0, 10)); timelineBox.setOpaque(false);
        JLabel t = label("Etapas da entrega"); timelineBox.add(t, BorderLayout.NORTH);
        timeline.setOpaque(false); timelineBox.add(timeline, BorderLayout.CENTER);
        esquerda.add(timelineBox, BorderLayout.SOUTH);

        JPanel direita = Theme.card(); direita.setLayout(new BorderLayout(0, 13));
        JLabel titulo = new JLabel("Responsável pela entrega"); titulo.setFont(Theme.SECTION); titulo.setForeground(Theme.TEXT); direita.add(titulo, BorderLayout.NORTH);
        JPanel meio = new JPanel(); meio.setLayout(new javax.swing.BoxLayout(meio, javax.swing.BoxLayout.Y_AXIS)); meio.setOpaque(false);
        meio.add(label("Entregador"));
        JLabel entregadorNome = entregador; entregadorNome.setFont(Theme.BODY); entregadorNome.setForeground(Theme.TEXT);
        entregadorNome.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        meio.add(javax.swing.Box.createVerticalStrut(6)); meio.add(entregadorNome);
        meio.add(javax.swing.Box.createVerticalStrut(22)); meio.add(label("Atualizar status"));
        novoStatus.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 44));
        novoStatus.setPreferredSize(new java.awt.Dimension(280, 44));
        Theme.accessible(novoStatus, "Atualizar status do pedido", "Escolha a nova situação para este pedido.");
        meio.add(javax.swing.Box.createVerticalStrut(6)); meio.add(novoStatus);
        meio.add(javax.swing.Box.createVerticalStrut(18));
        JLabel dica = new JLabel("<html>Confirme a atualização somente após validar a etapa da entrega.</html>"); dica.setForeground(Theme.MUTED); meio.add(dica);
        direita.add(meio, BorderLayout.CENTER);
        JPanel botoes = new JPanel(new GridLayout(0, 1, 0, 8)); botoes.setOpaque(false);
        JButton atualizar = Theme.primaryButton("Confirmar atualização"); atualizar.addActionListener(e -> atualizarStatus());
        JButton voltarBtn = Theme.secondaryButton("Voltar para pedidos"); voltarBtn.addActionListener(e -> voltar.run());
        botoes.add(atualizar); botoes.add(voltarBtn); direita.add(botoes, BorderLayout.SOUTH);
        grid.add(esquerda); grid.add(direita); add(grid, BorderLayout.CENTER);
    }

    private JLabel label(String text) { JLabel l = new JLabel(text); l.setFont(Theme.LABEL); l.setForeground(Theme.MUTED); return l; }

    public void setPedido(Pedido pedido) { this.pedidoAtual = pedido; atualizarTela(); }

    private void atualizarTela() {
        if (pedidoAtual == null) return;
        numero.setText("Pedido #" + pedidoAtual.getIdPedido());
        cliente.setText(pedidoAtual.getCliente() == null ? "—" : pedidoAtual.getCliente().getNome());
        telefone.setText(pedidoAtual.getCliente() == null ? "—" : pedidoAtual.getCliente().getTelefone());
        endereco.setText(pedidoAtual.getCliente() == null ? "—" : pedidoAtual.getCliente().getEndereco());
        dataPedido.setText(pedidoAtual.getDataPedido().format(DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm")));
        total.setText(Theme.money(pedidoAtual.calcularTotal()));
        entregador.setText(pedidoAtual.getEntregador() == null ? "A definir" : pedidoAtual.getEntregador().getNome());
        statusAtual.setText(pedidoAtual.getStatus().getDescricao());
        statusAtual.setOpaque(true); statusAtual.setForeground(corStatus(pedidoAtual.getStatus()));
        statusAtual.setBackground(fundoStatus(pedidoAtual.getStatus())); statusAtual.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        novoStatus.setSelectedItem(pedidoAtual.getStatus());
        montarTimeline();
    }

    private void montarTimeline() {
        timeline.removeAll();
        StatusPedido status = pedidoAtual.getStatus();
        java.time.LocalDateTime inicio = pedidoAtual.getDataPedido();
        boolean atribuido = pedidoAtual.getEntregador() != null;
        boolean saiu = status == StatusPedido.EM_ENTREGA || status == StatusPedido.ENTREGUE;
        boolean concluiu = status == StatusPedido.ENTREGUE;
        adicionarEtapa("Pedido recebido", "Pedido registrado no sistema", true, inicio.format(DateTimeFormatter.ofPattern("HH:mm")));
        adicionarEtapa("Entregador atribuído", atribuido ? pedidoAtual.getEntregador().getNome() : "Aguardando atribuição",
                atribuido, atribuido ? inicio.plusMinutes(2).format(DateTimeFormatter.ofPattern("HH:mm")) : "Aguardando");
        adicionarEtapa("Saiu para entrega", "Pedido em rota", saiu,
                saiu ? inicio.plusMinutes(10).format(DateTimeFormatter.ofPattern("HH:mm")) : "Aguardando");
        adicionarEtapa("Entrega concluída", "Confirmação de recebimento", concluiu,
                concluiu ? inicio.plusMinutes(35).format(DateTimeFormatter.ofPattern("HH:mm")) : "Aguardando");
        if (status == StatusPedido.CANCELADO) adicionarEtapa("Pedido cancelado", "Pedido encerrado", true, "Cancelado");
        timeline.revalidate(); timeline.repaint();
    }

    private void adicionarEtapa(String titulo, String detalhe, boolean concluida, String horario) {
        JPanel row = new JPanel(new BorderLayout(10, 0)); row.setOpaque(false);
        JLabel marker = new JLabel(concluida ? "●" : "○", SwingConstants.CENTER);
        marker.setForeground(concluida ? Theme.SUCCESS : Theme.MUTED); marker.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        JPanel text = new JPanel(new BorderLayout(0, 2)); text.setOpaque(false);
        JLabel t = new JLabel(titulo); t.setFont(Theme.LABEL); t.setForeground(Theme.TEXT);
        JLabel d = new JLabel(detalhe); d.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12)); d.setForeground(Theme.MUTED);
        text.add(t, BorderLayout.NORTH); text.add(d, BorderLayout.CENTER);
        JLabel h = new JLabel(horario); h.setForeground(Theme.MUTED); h.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 11));
        row.add(marker, BorderLayout.WEST); row.add(text, BorderLayout.CENTER); row.add(h, BorderLayout.EAST); timeline.add(row);
    }

    private Color corStatus(StatusPedido status) {
        return switch (status) { case ENTREGUE -> Theme.SUCCESS; case PENDENTE -> Theme.AMBER; case CANCELADO -> Theme.DANGER; default -> Theme.NAVY; };
    }
    private Color fundoStatus(StatusPedido status) {
        return switch (status) { case ENTREGUE -> new Color(0xE5, 0xF3, 0xEA); case PENDENTE -> new Color(0xFF, 0xF1, 0xD9); case CANCELADO -> new Color(0xFA, 0xE9, 0xEC); default -> new Color(0xE7, 0xEF, 0xF7); };
    }

    private void atualizarStatus() {
        if (pedidoAtual == null) return;
        StatusPedido status = (StatusPedido) novoStatus.getSelectedItem();
        if (status == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Confirma a alteração do pedido #" + pedidoAtual.getIdPedido()
                + " para '" + status.getDescricao() + "'?", "Confirmar atualização", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try { data.atualizarStatus(pedidoAtual, status); } catch (ErroDeDados ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao atualizar status", JOptionPane.ERROR_MESSAGE); return; }
        atualizarTela();
        JOptionPane.showMessageDialog(this, "Status do pedido atualizado para " + status.getDescricao() + ".", "Atualização concluída", JOptionPane.INFORMATION_MESSAGE);
    }
}
