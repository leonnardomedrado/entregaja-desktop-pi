package br.com.entregaja.ui;

import br.com.entregaja.model.Cliente;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ClienteFormPanel extends JPanel {
    private final AppData data;
    private final Runnable aoSalvar;
    private final Runnable aoCancelar;
    private final JTextField nome = new JTextField();
    private final JTextField telefone = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField endereco = new JTextField();
    private final JTextField bairro = new JTextField();
    private final JTextField cidade = new JTextField("Palmas");
    private final JTextField cep = new JTextField();

    public ClienteFormPanel(AppData data, Runnable aoSalvar, Runnable aoCancelar) {
        this.data = data; this.aoSalvar = aoSalvar; this.aoCancelar = aoCancelar;
        setLayout(new BorderLayout(16, 0)); setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24)); montar();
    }

    private void montar() {
        JPanel formulario = Theme.card(); formulario.setLayout(new BorderLayout(0, 14));
        JLabel titulo = new JLabel("Dados do cliente"); titulo.setFont(Theme.SECTION); titulo.setForeground(Theme.TEXT);
        JLabel ajuda = new JLabel("Preencha as informações de contato e endereço."); ajuda.setForeground(Theme.MUTED);
        JPanel tituloBox = new JPanel(new BorderLayout(0, 4)); tituloBox.setOpaque(false); tituloBox.add(titulo, BorderLayout.NORTH); tituloBox.add(ajuda, BorderLayout.SOUTH);
        formulario.add(tituloBox, BorderLayout.NORTH);

        JPanel campos = new JPanel(new java.awt.GridBagLayout()); campos.setOpaque(false);
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL; gc.weightx = 1; gc.weighty = 0;
        gc.insets = new java.awt.Insets(5, 0, 9, 14); gc.anchor = java.awt.GridBagConstraints.NORTHWEST;
        JPanel[] grupos = new JPanel[]{campo("Nome completo *", nome), campo("Telefone *", telefone),
            campo("E-mail", email), campo("CEP", cep), campo("Endereço e número *", endereco),
            campo("Bairro *", bairro), campo("Cidade *", cidade)};
        for (int i = 0; i < grupos.length; i++) {
            gc.gridx = i % 2; gc.gridy = i / 2; gc.weightx = 1;
            campos.add(grupos[i], gc);
        }
        formulario.add(campos, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0)); botoes.setOpaque(false);
        JButton salvar = Theme.primaryButton("Salvar cliente"); salvar.addActionListener(e -> salvar());
        JButton cancelar = Theme.secondaryButton("Cancelar"); cancelar.addActionListener(e -> { limpar(); aoCancelar.run(); });
        botoes.add(salvar); botoes.add(cancelar); formulario.add(botoes, BorderLayout.SOUTH);

        JPanel dica = Theme.card(); dica.setLayout(new BorderLayout(0, 10)); dica.setPreferredSize(new java.awt.Dimension(245, 180));
        JLabel dt = new JLabel("Dica de preenchimento"); dt.setFont(Theme.LABEL); dt.setForeground(Theme.TEXT);
        JLabel texto = new JLabel("<html>Campos marcados com * são obrigatórios.<br><br>Informe um telefone com DDD. O e-mail e o CEP serão validados quando preenchidos.</html>");
        texto.setForeground(Theme.MUTED); dica.add(dt, BorderLayout.NORTH); dica.add(texto, BorderLayout.CENTER);
        add(formulario, BorderLayout.CENTER); add(dica, BorderLayout.EAST);
    }

    private JPanel campo(String rotulo, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 6)); p.setOpaque(false);
        JLabel label = new JLabel(rotulo); label.setFont(Theme.LABEL); label.setForeground(Theme.TEXT);
        Theme.configureField(field, rotulo);
        p.add(label, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER); return p;
    }

    private void salvar() {
        String nomeValor = nome.getText().trim();
        String telefoneValor = telefone.getText().trim();
        String emailValor = email.getText().trim();
        String cepValor = cep.getText().trim();
        if (nomeValor.isEmpty() || telefoneValor.isEmpty() || endereco.getText().trim().isEmpty()
                || bairro.getText().trim().isEmpty() || cidade.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos obrigatórios indicados por *.", "Dados incompletos", JOptionPane.WARNING_MESSAGE); return;
        }
        String numeros = Theme.digits(telefoneValor);
        if (numeros.length() != 10 && numeros.length() != 11) {
            JOptionPane.showMessageDialog(this, "Informe um telefone válido com DDD (10 ou 11 dígitos).", "Telefone inválido", JOptionPane.WARNING_MESSAGE); telefone.requestFocusInWindow(); return;
        }
        if (!emailValor.isEmpty() && !emailValor.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Confira o formato do e-mail. Exemplo: nome@email.com.", "E-mail inválido", JOptionPane.WARNING_MESSAGE); email.requestFocusInWindow(); return;
        }
        if (!cepValor.isEmpty() && Theme.digits(cepValor).length() != 8) {
            JOptionPane.showMessageDialog(this, "O CEP deve conter oito números.", "CEP inválido", JOptionPane.WARNING_MESSAGE); cep.requestFocusInWindow(); return;
        }
        Cliente cliente = new Cliente(null, nomeValor, telefoneValor, endereco.getText().trim(), emailValor,
                bairro.getText().trim(), cidade.getText().trim(), cepValor);
        try {
            data.adicionarCliente(cliente);
            JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso! Código: " + cliente.getIdCliente(), "Cadastro concluído", JOptionPane.INFORMATION_MESSAGE);
            limpar(); aoSalvar.run();
        } catch (ErroDeDados ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha ao salvar cliente", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpar() {
        nome.setText(""); telefone.setText(""); email.setText(""); endereco.setText(""); bairro.setText(""); cidade.setText("Palmas"); cep.setText(""); nome.requestFocusInWindow();
    }
}
