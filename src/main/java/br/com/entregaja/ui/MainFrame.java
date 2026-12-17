package br.com.entregaja.ui;

import br.com.entregaja.model.Pedido;
import br.com.entregaja.model.Usuario;
import br.com.entregaja.service.AppData;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

public class MainFrame extends JFrame {
    private final Usuario usuario;
    private final AppData data = AppData.getInstance();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeNavKey = "dashboard";
    private final Map<String, String[]> headings = new LinkedHashMap<>();
    private final JLabel tituloPagina = new JLabel();
    private final JLabel descricaoPagina = new JLabel();

    private final DashboardPanel dashboard;
    private final ClientesPanel clientes;
    private final ClienteFormPanel novoCliente;
    private final ProdutosPanel produtos;
    private final EntregadoresPanel entregadores;
    private final PedidosPanel pedidos;
    private final NovoPedidoPanel novoPedido;
    private final AcompanharPedidoPanel acompanhar;
    private final RelatoriosPanel relatorios;
    private final ConfiguracoesPanel configuracoes;

    public MainFrame(Usuario usuario) {
        super("EntregaJá | Gestão de entregas");
        this.usuario = usuario;
        this.dashboard = new DashboardPanel(data, this::navegar, this::abrirPedido);
        this.clientes = new ClientesPanel(data, this::navegar);
        this.novoCliente = new ClienteFormPanel(data, () -> navegar("clientes"), () -> navegar("clientes"));
        this.produtos = new ProdutosPanel(data);
        this.entregadores = new EntregadoresPanel(data);
        this.pedidos = new PedidosPanel(data, this::navegar, this::abrirPedido);
        this.novoPedido = new NovoPedidoPanel(data, () -> navegar("pedidos"), this::abrirPedido);
        this.acompanhar = new AcompanharPedidoPanel(data, () -> navegar("pedidos"));
        this.relatorios = new RelatoriosPanel(data);
        this.configuracoes = new ConfiguracoesPanel();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 700));
        setSize(1280, 780);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        montarEstrutura();
        configurarAtalhos();
        navegar(usuario.getTipo() == br.com.entregaja.model.TipoUsuario.ENTREGADOR ? "pedidos" : "dashboard");
    }

    private void montarEstrutura() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(montarSidebar(), BorderLayout.WEST);

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(Theme.BACKGROUND);
        principal.add(montarTopo(), BorderLayout.NORTH);
        registrarPaginas();
        principal.add(cards, BorderLayout.CENTER);
        root.add(principal, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel montarSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(250, 0));
        side.setBackground(Theme.NAVY);
        side.setBorder(BorderFactory.createEmptyBorder(18, 12, 15, 12));

        JPanel brand = new JPanel(new BorderLayout(8, 4));
        brand.setOpaque(false);
        JLabel logo = new JLabel("ENTREGAJÁ");
        logo.setFont(new Font("Arial", Font.BOLD, 20)); logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("GESTÃO DE ENTREGAS");
        tagline.setFont(new Font("Arial", Font.PLAIN, 10)); tagline.setForeground(new Color(0xC7, 0xD8, 0xE6));
        brand.add(logo, BorderLayout.NORTH); brand.add(tagline, BorderLayout.SOUTH);
        brand.setBorder(BorderFactory.createEmptyBorder(6, 7, 27, 4));
        side.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false); menu.setLayout(new javax.swing.BoxLayout(menu, javax.swing.BoxLayout.Y_AXIS));
        adicionarGrupo(menu, "INÍCIO");
        adicionarNav(menu, "dashboard", "Visão geral");
        adicionarGrupo(menu, "OPERAÇÃO");
        adicionarNav(menu, "pedidos", "Pedidos");
        adicionarNav(menu, "clientes", "Clientes");
        adicionarNav(menu, "produtos", "Produtos");
        adicionarNav(menu, "entregadores", "Entregadores");
        adicionarGrupo(menu, "GESTÃO");
        adicionarNav(menu, "relatorios", "Relatórios");
        adicionarNav(menu, "configuracoes", "Configurações");
        JScrollPane scroll = new JScrollPane(menu);
        scroll.setBorder(null); scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        side.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.setOpaque(false);
        JLabel perfil = new JLabel("●  " + usuario.getNome());
        perfil.setForeground(Color.WHITE); perfil.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel tipo = new JLabel("     " + usuario.getTipo().toString().replace('_', ' '));
        tipo.setForeground(new Color(0xC7, 0xD8, 0xE6)); tipo.setFont(new Font("Arial", Font.PLAIN, 11));
        JButton sair = new JButton("Sair da conta");
        sair.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        sair.setForeground(Color.WHITE); sair.setBackground(new Color(0x20, 0x4B, 0x70));
        sair.setOpaque(true); sair.setContentAreaFilled(true); sair.setBorderPainted(false);
        sair.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        sair.setFocusPainted(true); sair.setHorizontalAlignment(SwingConstants.LEFT);
        sair.setFont(new Font("Arial", Font.BOLD, 13));
        sair.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        Theme.accessible(sair, "Sair da conta", "Encerra a sessão e retorna à tela de login.");
        bottom.add(perfil, BorderLayout.NORTH); bottom.add(tipo, BorderLayout.CENTER); bottom.add(sair, BorderLayout.SOUTH);
        bottom.setBorder(BorderFactory.createEmptyBorder(16, 5, 4, 5));
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private void adicionarGrupo(JPanel menu, String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(new Color(0x9E, 0xB5, 0xC8));
        label.setFont(new Font("Arial", Font.BOLD, 10));
        label.setBorder(BorderFactory.createEmptyBorder(17, 10, 7, 5));
        label.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(label);
    }

    private void adicionarNav(JPanel menu, String key, String texto) {
        JButton button = new JButton(texto);
        button.setIcon(new MenuIcon(key, Color.WHITE));
        button.setIconTextGap(14);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setHorizontalTextPosition(SwingConstants.RIGHT);
        button.setVerticalTextPosition(SwingConstants.CENTER);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0x1B, 0x43, 0x68));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setPreferredSize(new Dimension(220, 48));
        button.setMinimumSize(new Dimension(190, 48));
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 12));
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(true);
        button.setRolloverEnabled(true);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addActionListener(e -> navegar(key));
        boolean somenteEntregador = usuario.getTipo() == br.com.entregaja.model.TipoUsuario.ENTREGADOR;
        boolean visivelParaEntregador = key.equals("pedidos");
        if (somenteEntregador && !visivelParaEntregador) button.setVisible(false);
        Theme.accessible(button, texto, "Abre a seção " + texto + ". Atalho de teclado disponível quando indicado.");
        button.setToolTipText("Abrir " + texto);
        button.getAccessibleContext().setAccessibleDescription("Item de navegação: " + texto);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!key.equals(activeNavKey)) button.setBackground(new Color(0x25, 0x53, 0x77));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (!key.equals(activeNavKey)) button.setBackground(new Color(0x1B, 0x43, 0x68));
            }
        });
        navButtons.put(key, button);
        menu.add(button);
        menu.add(javax.swing.Box.createVerticalStrut(4));
    }

    private JPanel montarTopo() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.SURFACE);
        top.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 26, 16, 26)));
        JPanel labels = new JPanel(); labels.setOpaque(false); labels.setLayout(new javax.swing.BoxLayout(labels, javax.swing.BoxLayout.Y_AXIS));
        tituloPagina.setFont(Theme.SECTION); tituloPagina.setForeground(Theme.TEXT);
        descricaoPagina.setFont(new Font("Arial", Font.PLAIN, 13)); descricaoPagina.setForeground(Theme.MUTED);
        labels.add(tituloPagina); labels.add(javax.swing.Box.createVerticalStrut(4)); labels.add(descricaoPagina);
        top.add(labels, BorderLayout.WEST);
        JPanel user = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4)); user.setOpaque(false);
        JLabel initials = new JLabel("  " + usuario.getNome().substring(0, 1).toUpperCase() + "  ");
        initials.setOpaque(true); initials.setBackground(new Color(0xE7, 0xEF, 0xF5)); initials.setForeground(Theme.NAVY);
        initials.setFont(new Font("Arial", Font.BOLD, 14)); initials.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        JLabel userName = new JLabel(usuario.getNome().split(" ")[0]); userName.setFont(Theme.LABEL); userName.setForeground(Theme.TEXT);
        user.add(initials); user.add(userName); top.add(user, BorderLayout.EAST);
        return top;
    }

    private void registrarPaginas() {
        cards.setBackground(Theme.BACKGROUND);
        cards.add(dashboard, "dashboard");
        cards.add(clientes, "clientes");
        cards.add(novoCliente, "novoCliente");
        cards.add(produtos, "produtos");
        cards.add(entregadores, "entregadores");
        cards.add(pedidos, "pedidos");
        cards.add(novoPedido, "novoPedido");
        cards.add(acompanhar, "acompanhar");
        cards.add(relatorios, "relatorios");
        cards.add(configuracoes, "configuracoes");
        headings.put("dashboard", new String[]{"Visão geral", "Resumo da operação e atividades do dia"});
        headings.put("clientes", new String[]{"Clientes", "Gerencie os clientes cadastrados e seus endereços"});
        headings.put("novoCliente", new String[]{"Novo cliente", "Cadastre os dados para associar a pedidos"});
        headings.put("produtos", new String[]{"Produtos", "Gerencie o catálogo, preços e disponibilidade"});
        headings.put("entregadores", new String[]{"Entregadores", "Consulte e gerencie a disponibilidade para novas rotas"});
        headings.put("pedidos", new String[]{"Pedidos", "Acompanhe pedidos em andamento e o histórico de entregas"});
        headings.put("novoPedido", new String[]{"Novo pedido", "Adicione produtos e informe os dados de entrega"});
        headings.put("acompanhar", new String[]{"Acompanhar pedido", "Consulte a situação e atualize as etapas de entrega"});
        headings.put("relatorios", new String[]{"Relatórios", "Indicadores operacionais e resumo da atividade"});
        headings.put("configuracoes", new String[]{"Configurações", "Preferências de visualização e informações do protótipo"});
    }

    public void navegar(String pagina) {
        String[] heading = headings.get(pagina);
        if (heading == null) return;
        if (usuario.getTipo() == br.com.entregaja.model.TipoUsuario.ENTREGADOR
                && !(pagina.equals("pedidos") || pagina.equals("acompanhar"))) return;
        tituloPagina.setText(heading[0]); descricaoPagina.setText(heading[1]);
        String card = pagina;
        if (pagina.equals("novoCliente")) card = "novoCliente";
        if (pagina.equals("novoPedido")) card = "novoPedido";
        cardLayout.show(cards, card);
        String selected = pagina;
        if (selected.equals("novoCliente")) selected = "clientes";
        if (selected.equals("novoPedido") || selected.equals("acompanhar")) selected = "pedidos";
        activeNavKey = selected;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(selected);
            JButton nav = entry.getValue();
            nav.setForeground(Color.WHITE);
            nav.setBackground(active ? new Color(0x27, 0x59, 0x80) : new Color(0x1B, 0x43, 0x68));
            nav.setBorder(active
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(0x54, 0xC1, 0xB2)),
                            BorderFactory.createEmptyBorder(10, 10, 10, 12))
                    : BorderFactory.createEmptyBorder(10, 14, 10, 12));
        }
        atualizarDados();
    }

    private void atualizarDados() {
        dashboard.refresh(); clientes.refresh(); produtos.refresh(); entregadores.refresh(); pedidos.refresh();
        relatorios.refresh();
        if ("novoPedido".equals(currentCard())) novoPedido.refresh();
    }

    private String currentCard() {
        return tituloPagina.getText().equals("Novo pedido") ? "novoPedido" : "";
    }

    public void abrirPedido(Pedido pedido) {
        acompanhar.setPedido(pedido);
        navegar("acompanhar");
    }

    private void configurarAtalhos() {
        registrarAtalho("alt 1", "atalhoDashboard", () -> navegar("dashboard"));
        registrarAtalho("alt 2", "atalhoPedidos", () -> navegar("pedidos"));
        registrarAtalho("alt 3", "atalhoClientes", () -> navegar("clientes"));
        registrarAtalho("alt 4", "atalhoProdutos", () -> navegar("produtos"));
        registrarAtalho("alt 5", "atalhoEntregadores", () -> navegar("entregadores"));
    }

    private void registrarAtalho(String tecla, String nome, Runnable acao) {
        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), nome);
        getRootPane().getActionMap().put(nome, new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { acao.run(); }
        });
    }
}
