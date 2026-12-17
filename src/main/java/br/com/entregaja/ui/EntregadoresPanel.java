package br.com.entregaja.ui;

import br.com.entregaja.model.Entregador;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class EntregadoresPanel extends JPanel {
    private final AppData data;
    private final JTextField pesquisa = new JTextField(25);
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ENTREGADOR", "TELEFONE", "ENTREGAS", "DISPONIBILIDADE"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(model);

    public EntregadoresPanel(AppData data) {
        this.data = data;
        setLayout(new BorderLayout()); setBackground(Theme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 14));
        JPanel toolbar = new JPanel(new BorderLayout(10, 0)); toolbar.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); left.setOpaque(false);
        Theme.configureField(pesquisa, "Pesquisar entregador por nome ou telefone");
        left.add(new JLabel("Pesquisar:")); left.add(pesquisa); JButton filtros = Theme.secondaryButton("Filtros"); filtros.addActionListener(e -> refresh()); left.add(filtros);
        JButton novo = Theme.primaryButton("Novo entregador"); novo.addActionListener(e -> novoEntregador());
        toolbar.add(left, BorderLayout.WEST); toolbar.add(novo, BorderLayout.EAST); card.add(toolbar, BorderLayout.NORTH);
        Theme.styleTable(tabela); card.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); bottom.setOpaque(false);
        JButton disponibilidade = Theme.secondaryButton("Alterar disponibilidade"); disponibilidade.addActionListener(e -> alternarSelecionado()); bottom.add(disponibilidade);
        card.add(bottom, BorderLayout.SOUTH); add(card, BorderLayout.CENTER);
        pesquisa.getDocument().addDocumentListener(new DocumentListener() { public void insertUpdate(DocumentEvent e) { refresh(); } public void removeUpdate(DocumentEvent e) { refresh(); } public void changedUpdate(DocumentEvent e) { refresh(); } });
        refresh();
    }

    public void refresh() {
        String termo = pesquisa.getText().trim().toLowerCase(Locale.ROOT); model.setRowCount(0);
        for (Entregador e : data.getEntregadores()) {
            if (!(e.getNome() + " " + e.getTelefone()).toLowerCase(Locale.ROOT).contains(termo)) continue;
            model.addRow(new Object[]{e.getNome(), e.getTelefone(), e.getTotalEntregas(), e.isDisponivel() ? "Disponível" : "Em entrega"});
        }
    }

    private Entregador selecionado() {
        int row = tabela.getSelectedRow(); if (row < 0) { JOptionPane.showMessageDialog(this, "Selecione um entregador.", "Atenção", JOptionPane.INFORMATION_MESSAGE); return null; }
        String nome = String.valueOf(model.getValueAt(tabela.convertRowIndexToModel(row), 0));
        return data.getEntregadores().stream().filter(e -> e.getNome().equals(nome)).findFirst().orElse(null);
    }

    private void alternarSelecionado() {
        Entregador e = selecionado(); if (e == null) return;
        e.setDisponivel(!e.isDisponivel());
        try { data.atualizarEntregador(e); refresh(); } catch (ErroDeDados ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao atualizar entregador", JOptionPane.ERROR_MESSAGE); return; }
        JOptionPane.showMessageDialog(this, "Disponibilidade de " + e.getNome() + " atualizada.", "Entregador atualizado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void novoEntregador() {
        JTextField nome = new JTextField(); JTextField telefone = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4)); form.add(new JLabel("Nome completo *")); form.add(nome); form.add(new JLabel("Telefone *")); form.add(telefone);
        int r = JOptionPane.showConfirmDialog(this, form, "Novo entregador", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        String digitos = Theme.digits(telefone.getText());
        if (nome.getText().isBlank() || (digitos.length() != 10 && digitos.length() != 11)) {
            JOptionPane.showMessageDialog(this, "Informe nome e telefone válido com DDD.", "Dados inválidos", JOptionPane.WARNING_MESSAGE); return;
        }
        try {
            data.adicionarEntregador(new Entregador(null, nome.getText().trim(), telefone.getText().trim(), true, 0));
            refresh(); JOptionPane.showMessageDialog(this, "Entregador cadastrado e disponível.", "Cadastro concluído", JOptionPane.INFORMATION_MESSAGE);
        } catch (ErroDeDados ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao cadastrar entregador", JOptionPane.ERROR_MESSAGE);
        }
    }
}
