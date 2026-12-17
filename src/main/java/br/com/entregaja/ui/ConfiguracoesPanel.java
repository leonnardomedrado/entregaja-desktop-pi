package br.com.entregaja.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ConfiguracoesPanel extends JPanel {
    public ConfiguracoesPanel() {
        setLayout(new BorderLayout()); setBackground(Theme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        JPanel card = Theme.card(); card.setLayout(new BorderLayout(0, 14));
        JLabel titulo = new JLabel("Preferências de interface e acessibilidade"); titulo.setFont(Theme.SECTION); titulo.setForeground(Theme.TEXT); card.add(titulo, BorderLayout.NORTH);
        JPanel opcoes = new JPanel(new GridLayout(0, 1, 0, 10)); opcoes.setOpaque(false);
        JCheckBox teclado = new JCheckBox("Destacar foco de teclado em botões e campos", true);
        JCheckBox dicas = new JCheckBox("Exibir dicas ao posicionar o cursor nos controles", true);
        JCheckBox mensagens = new JCheckBox("Confirmar ações importantes antes de concluir", true);
        for (JCheckBox box : new JCheckBox[]{teclado, dicas, mensagens}) { box.setOpaque(false); box.setFont(Theme.BODY); opcoes.add(box); }
        JLabel info = new JLabel("<html><b>Sobre o EntregaJá</b><br>Etapa 4 do Projeto Integrador — EntregaJá.<br>Os cadastros, pedidos e itens são persistidos no banco MySQL entregaja_etapa4.<br>As alterações permanecem armazenadas após fechar o sistema.</html>");
        info.setForeground(Theme.MUTED);
        opcoes.add(info); card.add(opcoes, BorderLayout.CENTER);
        add(card, BorderLayout.NORTH);
    }
}
