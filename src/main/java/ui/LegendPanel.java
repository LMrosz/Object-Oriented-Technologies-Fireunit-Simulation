package ui;

import model.IncidentType;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Legenda: skróty i symbole używane na mapie i w logu. */
public class LegendPanel extends JPanel {

    private static final int ICON_X = 20;
    private static final int TEXT_X = 40;
    private static final int ROW = 22;

    public LegendPanel() {
        setPreferredSize(new Dimension(250, 8 * ROW + 12));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        var g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        var plain = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        var bold = plain.deriveFont(Font.BOLD);

        var y = ROW;
        g.setFont(bold);
        g.setColor(Color.BLACK);
        g.drawString("Zdarzenia", 8, y);
        g.setFont(plain);
        y = incidentRow(g, y + ROW, IncidentType.PZ, "pożar");
        y = incidentRow(g, y, IncidentType.MZ, "miejscowe zagrożenie");
        y = incidentRow(g, y, IncidentType.AF, "alarm fałszywy");

        g.setFont(bold);
        g.setColor(Color.BLACK);
        g.drawString("Mapa", 8, y);
        g.setFont(plain);
        y += ROW;

        g.setColor(MapPanel.STATION_COLOR);
        g.fillRect(ICON_X - 6, y - 10, 12, 12);
        g.setColor(Color.BLACK);
        g.drawString("jednostka (wolne / wszystkie wozy)", TEXT_X, y);
        y += ROW;

        TruckPainter.paint(g, ICON_X, y - 4, false, true);
        g.drawString("wóz jedzie lub działa", TEXT_X, y);
        y += ROW;

        TruckPainter.paint(g, ICON_X, y - 4, true, false);
        g.drawString("wóz wraca do jednostki", TEXT_X, y);
    }

    /** Wiersz zdarzenia; zwraca położenie następnego wiersza. */
    private int incidentRow(Graphics2D g, int y, IncidentType type, String name) {
        g.setColor(MapPanel.colorOf(type));
        g.fillOval(ICON_X - 6, y - 10, 12, 12);
        g.setColor(Color.BLACK);
        var vehicles = type.vehicles() > 0 ? " (" + type.vehicles() + " wozy)" : "";
        g.drawString(type + " - " + name + vehicles, TEXT_X, y);
        return y + ROW;
    }
}
