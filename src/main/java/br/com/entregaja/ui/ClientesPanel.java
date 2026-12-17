package br.com.entregaja.ui;

import br.com.entregaja.model.Cliente;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class ClientesPanel extends JPanel {
    private final AppData data;
    private final java.util.function.Consumer<String> navegar;
    private final JTextField pesquisa = new JTextField(28);
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"CLIENTE", "TELEFONE", "ENDEREÇO / BAIRRO", "PEDIDOS", "STATUS"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tabela = new JTable(model);

    public ClientesPanel(AppData data, java.util.function.Consumer<String> navegar) {
        this.data = data; this.navegar = navegar;
        setLayout(new BorderLayout(0, 15)); setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24)); montar(); refresh();
    }

    private void montar() {
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 14));
        JPanel toolbar = new JPanel(new BorderLayout(10, 0)); toolbar.setOpaque(false);
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); esquerda.setOpaque(false);
        JLabel label = new JLabel("Pesquisar:"); label.setFont(Theme.LABEL);
        Theme.configureField(pesquisa, "Pesquisar por nome, telefone ou endereço");
        pesquisa.setToolTipText("Digite nome, telefone ou endereço para filtrar os clientes");
        JButton filtrar = Theme.secondaryButton("Filtros");
        filtrar.addActionListener(e -> atualizarTabela());
        esquerda.add(label); esquerda.add(pesquisa); esquerda.add(filtrar);
        JButton novo = Theme.primaryButton("Novo cliente"); novo.addActionListener(e -> navegar.accept("novoCliente"));
        toolbar.add(esquerda, BorderLayout.WEST); toolbar.add(novo, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);
        Theme.styleTable(tabela); tabela.setFillsViewportHeight(true);
        tabela.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editarSelecionado(); } });
        card.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout()); bottom.setOpaque(false);
        JLabel rodape = new JLabel("Dica: pesquise por nome, telefone ou parte do endereço. Dê duplo clique para editar.");
        rodape.setForeground(Theme.MUTED); rodape.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 2));
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8)); acoes.setOpaque(false);
        JButton editar = Theme.secondaryButton("Editar selecionado"); editar.addActionListener(e -> editarSelecionado());
        JButton ativar = Theme.secondaryButton("Ativar / desativar"); ativar.addActionListener(e -> alternarSelecionado());
        acoes.add(editar); acoes.add(ativar);
        bottom.add(rodape, BorderLayout.NORTH); bottom.add(acoes, BorderLayout.SOUTH);
        card.add(bottom, BorderLayout.SOUTH); add(card, BorderLayout.CENTER);
        pesquisa.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { atualizarTabela(); }
            public void removeUpdate(DocumentEvent e) { atualizarTabela(); }
            public void changedUpdate(DocumentEvent e) { atualizarTabela(); }
        });
    }

    public void refresh() { atualizarTabela(); }

    private void atualizarTabela() {
        String termo = pesquisa.getText().trim().toLowerCase(Locale.ROOT);
        model.setRowCount(0);
        for (Cliente c : data.getClientes()) {
            String alvo = (c.getNome() + " " + c.getTelefone() + " " + c.getEndereco() + " " + c.getBairro() + " " + c.getCidade()).toLowerCase(Locale.ROOT);
            if (!alvo.contains(termo)) continue;
            model.addRow(new Object[]{c.getNome(), c.getTelefone(), c.getBairro() + " / " + c.getCidade(),
                data.contarPedidosDoCliente(c), c.isAtivo() ? "Ativo" : "Inativo"});
        }
    }

    private Cliente selecionado() {
        int row = tabela.getSelectedRow();
        if (row < 0) { javax.swing.JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela.", "Nenhum cliente selecionado", javax.swing.JOptionPane.INFORMATION_MESSAGE); return null; }
        String nome = String.valueOf(model.getValueAt(tabela.convertRowIndexToModel(row), 0));
        return data.getClientes().stream().filter(x -> x.getNome().equals(nome)).findFirst().orElse(null);
    }

    private void alternarSelecionado() {
        Cliente c = selecionado(); if (c == null) return;
        c.setAtivo(!c.isAtivo());
        try { data.atualizarCliente(c); atualizarTabela(); } catch (ErroDeDados ex) { javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao atualizar cliente", javax.swing.JOptionPane.ERROR_MESSAGE); return; }
        javax.swing.JOptionPane.showMessageDialog(this, "Cadastro de " + c.getNome() + " atualizado para " + (c.isAtivo() ? "Ativo" : "Inativo") + ".",
                "Cliente atualizado", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarSelecionado() {
        Cliente c = selecionado(); if (c == null) return;
        JTextField nome = new JTextField(c.getNome());
        JTextField telefone = new JTextField(c.getTelefone());
        JTextField endereco = new JTextField(c.getEndereco());
        JTextField email = new JTextField(c.getEmail() == null ? "" : c.getEmail());
        JTextField bairro = new JTextField(c.getBairro() == null ? "" : c.getBairro());
        JTextField cidade = new JTextField(c.getCidade() == null ? "" : c.getCidade());
        JTextField cep = new JTextField(c.getCep() == null ? "" : c.getCep());
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Nome completo *")); form.add(nome);
        form.add(new JLabel("Telefone *")); form.add(telefone);
        form.add(new JLabel("Endereço *")); form.add(endereco);
        form.add(new JLabel("E-mail")); form.add(email);
        form.add(new JLabel("Bairro *")); form.add(bairro);
        form.add(new JLabel("Cidade *")); form.add(cidade);
        form.add(new JLabel("CEP")); form.add(cep);
        int result = javax.swing.JOptionPane.showConfirmDialog(this, form, "Editar cliente", javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) return;
        String digits = Theme.digits(telefone.getText());
        if (nome.getText().isBlank() || endereco.getText().isBlank() || bairro.getText().isBlank() || cidade.getText().isBlank()
                || (digits.length() != 10 && digits.length() != 11)) {
            javax.swing.JOptionPane.showMessageDialog(this, "Preencha os campos obrigatórios e informe telefone com DDD (10 ou 11 dígitos).", "Dados inválidos", javax.swing.JOptionPane.WARNING_MESSAGE); return;
        }
        if (!email.getText().isBlank() && !email.getText().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Informe um e-mail válido.", "E-mail inválido", javax.swing.JOptionPane.WARNING_MESSAGE); return;
        }
        c.setNome(nome.getText().trim()); c.setTelefone(telefone.getText().trim()); c.setEndereco(endereco.getText().trim());
        c.setEmail(email.getText().trim()); c.setBairro(bairro.getText().trim()); c.setCidade(cidade.getText().trim()); c.setCep(cep.getText().trim());
        try { data.atualizarCliente(c); atualizarTabela(); } catch (ErroDeDados ex) { javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao atualizar cliente", javax.swing.JOptionPane.ERROR_MESSAGE); return; }
        javax.swing.JOptionPane.showMessageDialog(this, "Dados do cliente atualizados.", "Atualização concluída", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }
}
