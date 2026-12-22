package ui;

import model.Pipe;
import model.Vershina;
import model.WaterNetwork;

import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GraphPanel extends JPanel {

    private final WaterNetwork network;
    private Set<Pipe> cutPipes = new HashSet<>();

    public GraphPanel(WaterNetwork network) {
        this.network = network;

        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(850, 550));
    }

    public void setCutPipes(List<Pipe> pipes) {
        cutPipes = new HashSet<>(pipes);
        repaint();
    }

    public void clearCut() {
        cutPipes.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        drawPipes(g2);
        drawVertices(g2);

        g2.dispose();
    }

    private void drawPipes(Graphics2D g2) {
        for (Pipe pipe : network.getPipes()) {

            Vershina from = pipe.getFrom();
            Vershina to = pipe.getTo();

            int x1 = from.getX();
            int y1 = from.getY();
            int x2 = to.getX();
            int y2 = to.getY();

            if (pipe.isClosed()) {
                g2.setColor(Color.RED);
                g2.setStroke(new BasicStroke(3));
            } else if (cutPipes.contains(pipe)) {
                g2.setColor(Color.ORANGE);
                g2.setStroke(new BasicStroke(5));
            } else {
                g2.setColor(Color.GRAY);
                g2.setStroke(new BasicStroke(2));
            }

            g2.drawLine(x1, y1, x2, y2);

            drawArrow(g2, x1, y1, x2, y2);

            String label = pipe.getCapacity() + " / " + pipe.getFlow();

            int centerX = (x1 + x2) / 2;
            int centerY = (y1 + y2) / 2;

            g2.setColor(Color.BLACK);
            g2.drawString(label, centerX + 5, centerY - 5);
        }
    }

    private void drawArrow(
            Graphics2D g2,
            int x1, int y1,
            int x2, int y2
    ) {
        double angle = Math.atan2(y2 - y1, x2 - x1);

        int arrowSize = 12;

        int x3 = (int) (x2 - arrowSize * Math.cos(angle - Math.PI / 6));
        int y3 = (int) (y2 - arrowSize * Math.sin(angle - Math.PI / 6));

        int x4 = (int) (x2 - arrowSize * Math.cos(angle + Math.PI / 6));
        int y4 = (int) (y2 - arrowSize * Math.sin(angle + Math.PI / 6));

        Polygon arrow = new Polygon();

        arrow.addPoint(x2, y2);
        arrow.addPoint(x3, y3);
        arrow.addPoint(x4, y4);

        g2.fillPolygon(arrow);
    }

    private void drawVertices(Graphics2D g2) {
        for (Vershina vertex : network.getVertices()) {

            int x = vertex.getX();
            int y = vertex.getY();

            Color color;

            if (vertex == network.getSource()) {
                color = new Color(80, 180, 100);
            } else if (vertex == network.getSink()) {
                color = new Color(220, 90, 90);
            } else {
                color = new Color(80, 140, 210);
            }

            g2.setColor(color);
            g2.fillOval(x - 25, y - 25, 50, 50);

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x - 25, y - 25, 50, 50);

            g2.setFont(new Font("Arial", Font.BOLD, 12));

            FontMetrics metrics = g2.getFontMetrics();

            String name = vertex.getName();

            int textX = x - metrics.stringWidth(name) / 2;
            int textY = y + 45;

            g2.drawString(name, textX, textY);
        }
    }
}