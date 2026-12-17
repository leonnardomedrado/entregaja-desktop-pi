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

public final class ActionIcon implements Icon {
    private final String type;
    private final Color color;

    public ActionIcon(String type, Color color) {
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
            g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            switch (type) {
                case "login" -> drawLogin(g);
                case "order-add" -> drawOrderAdd(g);
                case "person-add" -> drawPersonAdd(g);
                case "box-add" -> drawBoxAdd(g);
                case "truck-add" -> drawTruckAdd(g);
                default -> drawAdd(g);
            }
        } finally {
            g.dispose();
        }
    }

    private void drawAdd(Graphics2D g) {
        g.draw(new Ellipse2D.Float(2, 2, 18, 18));
        g.draw(new Line2D.Float(11, 6, 11, 16));
        g.draw(new Line2D.Float(6, 11, 16, 11));
    }

    private void drawLogin(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(2, 2, 10, 18, 1.5f, 1.5f));
        g.draw(new Line2D.Float(8, 11, 20, 11));
        g.draw(new Line2D.Float(15, 6, 20, 11));
        g.draw(new Line2D.Float(15, 16, 20, 11));
        g.fill(new Ellipse2D.Float(8, 10, 1.8f, 1.8f));
    }

    private void drawOrderAdd(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(2, 1, 13, 19, 2, 2));
        g.draw(new Line2D.Float(5, 6, 12, 6));
        g.draw(new Line2D.Float(5, 10, 12, 10));
        g.draw(new Line2D.Float(5, 14, 10, 14));
        g.draw(new Ellipse2D.Float(12, 12, 8, 8));
        g.draw(new Line2D.Float(16, 14, 16, 18));
        g.draw(new Line2D.Float(14, 16, 18, 16));
    }

    private void drawPersonAdd(Graphics2D g) {
        g.draw(new Ellipse2D.Float(3, 1, 8, 8));
        Path2D body = new Path2D.Float();
        body.moveTo(1, 20); body.lineTo(1, 17);
        body.quadTo(1, 11, 7, 11); body.quadTo(11, 11, 13, 15);
        g.draw(body);
        g.draw(new Ellipse2D.Float(13, 12, 8, 8));
        g.draw(new Line2D.Float(17, 14, 17, 18));
        g.draw(new Line2D.Float(15, 16, 19, 16));
    }

    private void drawBoxAdd(Graphics2D g) {
        Path2D box = new Path2D.Float();
        box.moveTo(1, 6); box.lineTo(9, 2); box.lineTo(17, 6); box.lineTo(9, 11); box.closePath();
        box.moveTo(1, 6); box.lineTo(1, 15); box.lineTo(9, 20); box.lineTo(17, 15); box.lineTo(17, 6);
        g.draw(box);
        g.draw(new Line2D.Float(9, 11, 9, 20));
        g.draw(new Ellipse2D.Float(13, 12, 8, 8));
        g.draw(new Line2D.Float(17, 14, 17, 18));
        g.draw(new Line2D.Float(15, 16, 19, 16));
    }

    private void drawTruckAdd(Graphics2D g) {
        g.draw(new RoundRectangle2D.Float(1, 5, 11, 10, 1, 1));
        Path2D cab = new Path2D.Float();
        cab.moveTo(12, 8); cab.lineTo(16, 8); cab.lineTo(20, 12); cab.lineTo(20, 15); cab.lineTo(12, 15);
        g.draw(cab);
        g.draw(new Ellipse2D.Float(3, 13, 5, 5));
        g.draw(new Ellipse2D.Float(14, 13, 5, 5));
        g.draw(new Line2D.Float(5, 2, 5, 5));
        g.draw(new Line2D.Float(3, 3.5f, 7, 3.5f));
    }
}
