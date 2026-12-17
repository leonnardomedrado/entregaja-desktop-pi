package br.com.entregaja.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

public final class MenuIcon implements Icon {
    private final String type;
    private final Color color;

    public MenuIcon(String type, Color color) {
        this.type = type;
        this.color = color;
    }

    @Override public int getIconWidth() { return 22; }
    @Override public int getIconHeight() { return 22; }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.translate(x + 1, y + 1);
            g.setColor(color);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            switch (type) {
                case "dashboard" -> drawDashboard(g);
                case "pedidos" -> drawOrders(g);
                case "clientes" -> drawPeople(g);
                case "produtos" -> drawBox(g);
                case "entregadores" -> drawTruck(g);
                case "relatorios" -> drawChart(g);
                case "configuracoes" -> drawSettings(g);
                default -> drawDashboard(g);
            }
        } finally {
            g.dispose();
        }
    }

    private void drawDashboard(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(1, 1, 8, 8, 2, 2));
        g.draw(new RoundRectangle2D.Float(12, 1, 8, 8, 2, 2));
        g.draw(new RoundRectangle2D.Float(1, 12, 8, 8, 2, 2));
        g.draw(new RoundRectangle2D.Float(12, 12, 8, 8, 2, 2));
    }

    private void drawOrders(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(4, 1, 14, 19, 2, 2));
        g.draw(new Line2D.Float(7, 7, 15, 7));
        g.draw(new Line2D.Float(7, 11, 15, 11));
        g.draw(new Line2D.Float(7, 15, 13, 15));
        g.draw(new Line2D.Float(8, 1, 8, 4));
        g.draw(new Line2D.Float(14, 1, 14, 4));
    }

    private void drawPeople(Graphics2D g) {
        g.draw(new Ellipse2D.Float(7, 1, 8, 8));
        Path2D body = new Path2D.Float();
        body.moveTo(2, 20); body.lineTo(2, 17);
        body.quadTo(2, 12, 7, 11); body.lineTo(15, 11);
        body.quadTo(20, 12, 20, 17); body.lineTo(20, 20);
        g.draw(body);
    }

    private void drawBox(Graphics2D g) {
        Path2D p = new Path2D.Float();
        p.moveTo(2, 6); p.lineTo(11, 1); p.lineTo(20, 6); p.lineTo(11, 11); p.closePath();
        p.moveTo(2, 6); p.lineTo(2, 16); p.lineTo(11, 21); p.lineTo(20, 16); p.lineTo(20, 6);
        g.draw(p);
        g.draw(new Line2D.Float(11, 11, 11, 21));
        g.draw(new Line2D.Float(6, 4, 15, 9));
    }

    private void drawTruck(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(1, 5, 12, 10, 1, 1));
        Path2D cab = new Path2D.Float();
        cab.moveTo(13, 8); cab.lineTo(17, 8); cab.lineTo(21, 12); cab.lineTo(21, 15); cab.lineTo(13, 15);
        g.draw(cab);
        g.draw(new Ellipse2D.Float(4, 13, 5, 5));
        g.draw(new Ellipse2D.Float(15, 13, 5, 5));
    }

    private void drawChart(Graphics2D g) {
        g.draw(new Line2D.Float(2, 20, 20, 20));
        g.draw(new Line2D.Float(2, 2, 2, 20));
        g.draw(new RoundRectangle2D.Float(5, 12, 3, 7, 1, 1));
        g.draw(new RoundRectangle2D.Float(10, 8, 3, 11, 1, 1));
        g.draw(new RoundRectangle2D.Float(15, 3, 3, 16, 1, 1));
    }

    private void drawSettings(Graphics2D g) {
        g.draw(new Ellipse2D.Float(5, 5, 12, 12));
        g.draw(new Ellipse2D.Float(9, 9, 4, 4));
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4.0;
            float x1 = (float) (11 + Math.cos(a) * 7);
            float y1 = (float) (11 + Math.sin(a) * 7);
            float x2 = (float) (11 + Math.cos(a) * 10);
            float y2 = (float) (11 + Math.sin(a) * 10);
            g.draw(new Line2D.Float(x1, y1, x2, y2));
        }
    }
}
