package br.com.entregaja.ui;

import br.com.entregaja.model.Produto;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class ProdutosPanel extends JPanel {
    private final AppData data;
    private final JTextField pesquisa = new JTextField(25);
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"PRODUTO", "CATEGORIA", "PREÇO", "DISPONIBILIDADE"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(model);

    public ProdutosPanel(AppData data) {
        this.data = data;
        setLayout(new BorderLayout()); setBackground(Theme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 14));
        JPanel toolbar = new JPanel(new BorderLayout(10, 0)); toolbar.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); left.setOpaque(false);
        Theme.configureField(pesquisa, "Pesquisar por produto ou categoria");
        left.add(new JLabel("Pesquisar:")); left.add(pesquisa); JButton filtros = Theme.secondaryButton("Filtros"); filtros.addActionListener(e -> refresh()); left.add(filtros);
        JButton novo = Theme.primaryButton("Novo produto"); novo.addActionListener(e -> editarProduto(null));
        toolbar.add(left, BorderLayout.WEST); toolbar.add(novo, BorderLayout.EAST); card.add(toolbar, BorderLayout.NORTH);
        Theme.styleTable(tabela); card.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); bottom.setOpaque(false);
        JButton editar = Theme.secondaryButton("Editar selecionado"); editar.addActionListener(e -> editarSelecionado());
        JButton ativar = Theme.secondaryButton("Ativar / desativar"); ativar.addActionListener(e -> alternarSelecionado());
        bottom.add(editar); bottom.add(ativar); card.add(bottom, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
        pesquisa.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); } public void removeUpdate(DocumentEvent e) { refresh(); } public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        tabela.addMouseListener(new java.awt.event.MouseAdapter() { @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) editarSelecionado(); } });
        refresh();
    }

    public void refresh() {
        String termo = pesquisa.getText().trim().toLowerCase(Locale.ROOT); model.setRowCount(0);
        for (Produto p : data.getProdutos()) {
            if (!(p.getNome() + " " + p.getCategoria()).toLowerCase(Locale.ROOT).contains(termo)) continue;
            model.addRow(new Object[]{p.getNome(), p.getCategoria(), Theme.money(p.getPreco()), p.isAtivo() ? "Disponível" : "Indisponível"});
        }
    }

    private Produto selecionado() {
        int row = tabela.getSelectedRow(); if (row < 0) { JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.", "Nenhum produto selecionado", JOptionPane.INFORMATION_MESSAGE); return null; }
        String nome = String.valueOf(model.getValueAt(tabela.convertRowIndexToModel(row), 0));
        return data.getProdutos().stream().filter(p -> p.getNome().equals(nome)).findFirst().orElse(null);
    }

    private void alternarSelecionado() {
        Produto p = selecionado(); if (p == null) return; p.setAtivo(!p.isAtivo());
        try { data.atualizarProduto(p); refresh(); } catch (ErroDeDados ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao atualizar produto", JOptionPane.ERROR_MESSAGE); return; }
        JOptionPane.showMessageDialog(this, "Disponibilidade atualizada para " + (p.isAtivo() ? "Disponível" : "Indisponível") + ".", "Produto atualizado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarSelecionado() { Produto p = selecionado(); if (p != null) editarProduto(p); }

    private void editarProduto(Produto existente) {
        JTextField nome = new JTextField(existente == null ? "" : existente.getNome());
        JTextField categoria = new JTextField(existente == null ? "" : existente.getCategoria());
        JTextField preco = new JTextField(existente == null ? "" : existente.getPreco().toPlainString().replace('.', ','));
        JTextField descricao = new JTextField(existente == null ? "" : existente.getDescricao());
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Nome do produto *")); form.add(nome);
        form.add(new JLabel("Categoria *")); form.add(categoria);
        form.add(new JLabel("Preço (R$) *")); form.add(preco);
        form.add(new JLabel("Descrição")); form.add(descricao);
        int result = JOptionPane.showConfirmDialog(this, form, existente == null ? "Novo produto" : "Editar produto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            if (nome.getText().isBlank() || categoria.getText().isBlank()) throw new IllegalArgumentException("Informe o nome e a categoria do produto.");
            String precoInformado = preco.getText().trim().replace("R$", "").replace(" ", "");
            if (precoInformado.contains(",")) precoInformado = precoInformado.replace(".", "").replace(',', '.');
            BigDecimal valor = new BigDecimal(precoInformado);
            if (valor.signum() <= 0) throw new IllegalArgumentException("O preço deve ser maior que zero.");
            if (existente == null) data.adicionarProduto(new Produto(null, nome.getText().trim(), valor, descricao.getText().trim(), categoria.getText().trim()));
            else { existente.setNome(nome.getText().trim()); existente.setCategoria(categoria.getText().trim()); existente.setPreco(valor); existente.setDescricao(descricao.getText().trim()); data.atualizarProduto(existente); }
            refresh(); JOptionPane.showMessageDialog(this, "Produto salvo com sucesso.", "Cadastro de produto", JOptionPane.INFORMATION_MESSAGE);
        } catch (ErroDeDados ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao salvar produto", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe um preço válido. Exemplo: 25,90.", "Preço inválido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Verifique os dados", JOptionPane.WARNING_MESSAGE);
        }
    }
}
