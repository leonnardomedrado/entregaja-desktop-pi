package br.com.entregaja.ui;

import br.com.entregaja.model.Usuario;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.service.AppData;
import br.com.entregaja.infra.ErroDeDados;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
    private final JTextField campoUsuario = new JTextField(22);
    private final JPasswordField campoSenha = new JPasswordField(22);

    public LoginFrame() {
        super("EntregaJá | Acesso ao sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 620));
        setSize(1040, 680);
        setLocationRelativeTo(null);
        montarTela();
    }

    private void montarTela() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(painelMarca(), BorderLayout.WEST);
        root.add(painelLogin(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel painelMarca() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(390, 640));
        panel.setBackground(Theme.NAVY);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(8, 38, 8, 38);
        JLabel marca = new JLabel("ENTREGAJÁ", SwingConstants.LEFT);
        marca.setForeground(Color.WHITE); marca.setFont(new Font("Arial", Font.BOLD, 25));
        c.gridy = 0; c.weighty = 0; c.anchor = GridBagConstraints.NORTHWEST; panel.add(marca, c);
        JLabel titulo = new JLabel("<html>Entregas organizadas,<br>do pedido à porta.</html>");
        titulo.setForeground(Color.WHITE); titulo.setFont(new Font("Arial", Font.BOLD, 30));
        c.gridy = 1; c.insets = new Insets(65, 38, 12, 38); panel.add(titulo, c);
        JLabel texto = new JLabel("Um só lugar para acompanhar a operação.");
        texto.setForeground(new Color(0xD8, 0xE6, 0xF1)); texto.setFont(new Font("Arial", Font.PLAIN, 16));
        c.gridy = 2; c.insets = new Insets(4, 38, 8, 38); panel.add(texto, c);
        JLabel rodape = new JLabel("ENTREGAJÁ  •  SISTEMA DESKTOP");
        rodape.setForeground(new Color(0xC6, 0xD7, 0xE5)); rodape.setFont(new Font("Arial", Font.BOLD, 11));
        c.gridy = 3; c.weighty = 1; c.anchor = GridBagConstraints.SOUTHWEST; c.insets = new Insets(12, 38, 28, 38); panel.add(rodape, c);
        return panel;
    }

    private JPanel painelLogin() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Theme.BACKGROUND);
        JPanel card = Theme.card();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(430, 430));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridwidth = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(7, 30, 7, 30);
        JLabel titulo = new JLabel("Acessar o sistema");
        titulo.setFont(new Font("Arial", Font.BOLD, 25)); titulo.setForeground(Theme.TEXT);
        c.gridy = 0; c.insets = new Insets(22, 30, 4, 30); card.add(titulo, c);
        JLabel subtitulo = new JLabel("Entre com suas credenciais de trabalho.");
        subtitulo.setForeground(Theme.MUTED); c.gridy = 1; c.insets = new Insets(0, 30, 18, 30); card.add(subtitulo, c);
        JLabel userLabel = new JLabel("Usuário *"); userLabel.setFont(Theme.LABEL);
        c.gridy = 2; c.insets = new Insets(5, 30, 3, 30); card.add(userLabel, c);
        Theme.configureField(campoUsuario, "Nome de usuário");
        c.gridy = 3; c.insets = new Insets(3, 30, 10, 30); card.add(campoUsuario, c);
        JLabel passLabel = new JLabel("Senha *"); passLabel.setFont(Theme.LABEL);
        c.gridy = 4; c.insets = new Insets(5, 30, 3, 30); card.add(passLabel, c);
        campoSenha.setFont(Theme.BODY); campoSenha.setBorder(campoUsuario.getBorder());
        Theme.accessible(campoSenha, "Senha", "Digite a senha da conta.");
        campoSenha.setToolTipText("Digite sua senha");
        c.gridy = 5; c.insets = new Insets(3, 30, 20, 30); card.add(campoSenha, c);
        JButton entrar = Theme.primaryButton("Entrar");
        entrar.setPreferredSize(new Dimension(300, 44));
        entrar.addActionListener(e -> autenticar());
        c.gridy = 6; c.insets = new Insets(5, 30, 8, 30); card.add(entrar, c);
        JButton ajuda = Theme.secondaryButton("Ajuda para acessar");
        ajuda.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Acesso de demonstração:\nadmin / admin123\natendente / atendente123\nentregador / entregador123",
                "Credenciais de teste", JOptionPane.INFORMATION_MESSAGE));
        c.gridy = 7; c.insets = new Insets(5, 30, 10, 30); card.add(ajuda, c);
        JLabel demo = new JLabel("Autenticação e dados armazenados no MySQL");
        demo.setForeground(Theme.MUTED); demo.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridy = 8; c.insets = new Insets(3, 30, 18, 30); card.add(demo, c);
        wrap.add(card);
        campoSenha.addActionListener(e -> autenticar());
        getRootPane().setDefaultButton(entrar);
        return wrap;
    }

    private void autenticar() {
        String login = campoUsuario.getText().trim().toLowerCase(Locale.ROOT);
        char[] senha = campoSenha.getPassword();
        if (login.isBlank() || senha.length == 0) {
            JOptionPane.showMessageDialog(this, "Informe o usuário e a senha.", "Dados obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Usuario usuario = AppData.getInstance().autenticar(login, senha);
            if (usuario == null) {
                JOptionPane.showMessageDialog(this, "Usuário ou senha inválidos. Verifique suas credenciais.",
                        "Acesso não autorizado", JOptionPane.WARNING_MESSAGE);
                campoSenha.setText(""); campoSenha.requestFocusInWindow(); return;
            }
            JOptionPane.showMessageDialog(this, "Olá, " + usuario.getNome() + "! Acesso de "
                    + usuario.getTipo().toString().replace('_', ' ') + " liberado.",
                    "Bem-vindo ao EntregaJá", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new MainFrame(usuario).setVisible(true);
        } catch (ErroDeDados ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha na conexão com o banco", JOptionPane.ERROR_MESSAGE);
        } finally {
            java.util.Arrays.fill(senha, '\0');
        }
    }
}
