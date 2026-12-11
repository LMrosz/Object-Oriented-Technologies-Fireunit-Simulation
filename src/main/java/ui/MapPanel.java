package ui;

import model.IncidentType;
import model.Location;
import simulation.IncidentGenerator;
import simulation.Simulation;
import station.FireStation;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;

/** Mapa: jednostki, zdarzenia i samochody w drodze. Tylko odczytuje stan symulacji. */
public class MapPanel extends JPanel {

    // margines wokół prostokąta z polecenia (jednostka Szkoły Aspirantów leży tuż za nim)
    private static final int MARGIN = 55;

    // kolory wspólne dla mapy i legendy
    static final Color STATION_COLOR = new Color(30, 70, 160);

    static Color colorOf(IncidentType type) {
        return switch (type) {
            case PZ -> new Color(220, 40, 40);
            case MZ -> new Color(240, 150, 0);
            case AF -> Color.GRAY;
        };
    }

    private final Simulation simulation;

    public MapPanel(Simulation simulation) {
        this.simulation = simulation;
        setPreferredSize(new Dimension(720, 540));
        setBackground(new Color(238, 240, 232));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        var g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawArea(g);
        drawRoutes(g);
        drawIncidents(g);
        simulation.stations().forEach(station -> drawStation(g, station));
        simulation.stations().forEach(station -> drawVehicles(g, station));
        drawIncidentLabels(g);   // na wierzchu, żeby wozy ich nie zasłaniały
    }

    /** Przeliczenie współrzędnych geograficznych na piksele. */
    private Point toPoint(Location location) {
        var northWest = IncidentGenerator.NORTH_WEST;
        var southEast = IncidentGenerator.SOUTH_EAST;
        var x = (location.lon() - northWest.lon()) / (southEast.lon() - northWest.lon());
        var y = (northWest.lat() - location.lat()) / (northWest.lat() - southEast.lat());
        return new Point(MARGIN + (int) (x * (getWidth() - 2 * MARGIN)),
                MARGIN + (int) (y * (getHeight() - 2 * MARGIN)));
    }

    private void drawArea(Graphics2D g) {
        var topLeft = toPoint(IncidentGenerator.NORTH_WEST);
        var bottomRight = toPoint(IncidentGenerator.SOUTH_EAST);
        g.setColor(Color.GRAY);
        g.drawRect(topLeft.x, topLeft.y, bottomRight.x - topLeft.x, bottomRight.y - topLeft.y);
    }

    private void drawRoutes(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 50));
        simulation.stations().forEach(station -> {
            var from = toPoint(station.location());
            for (var vehicle : station.vehicles()) {
                var incident = vehicle.state().incident();
                if (incident != null) {
                    var to = toPoint(incident.location());
                    g.drawLine(from.x, from.y, to.x, to.y);
                }
            }
        });
    }

    private void drawIncidents(Graphics2D g) {
        for (var incident : simulation.activeIncidents()) {
            var point = toPoint(incident.location());
            g.setColor(colorOf(incident.typeAt(simulation.tick())));
            g.fillOval(point.x - 8, point.y - 8, 16, 16);
        }
    }

    private void drawIncidentLabels(Graphics2D g) {
        g.setColor(Color.BLACK);
        for (var incident : simulation.activeIncidents()) {
            var point = toPoint(incident.location());
            g.drawString(incident.typeAt(simulation.tick()) + " #" + incident.id(), point.x - 18, point.y + 22);
        }
    }

    private void drawStation(Graphics2D g, FireStation station) {
        var point = toPoint(station.location());
        g.setColor(STATION_COLOR);
        g.fillRect(point.x - 7, point.y - 7, 14, 14);
        g.setColor(Color.BLACK);
        var label = station.name() + " (" + station.freeVehicles() + "/" + station.vehicles().size() + ")";
        // opis nie może wyjść poza prawą krawędź mapy
        var labelX = Math.min(point.x - 30, getWidth() - g.getFontMetrics().stringWidth(label) - 4);
        g.drawString(label, labelX, point.y + 20);
    }

    private void drawVehicles(Graphics2D g, FireStation station) {
        var from = toPoint(station.location());
        var vehicles = station.vehicles();
        for (var i = 0; i < vehicles.size(); i++) {
            var state = vehicles.get(i).state();
            var incident = state.incident();
            if (incident == null) {
                continue;
            }
            var to = toPoint(incident.location());
            // przesunięcie zależne od numeru wozu, żeby jadące razem się nie zakrywały
            var x = (int) (from.x + (to.x - from.x) * state.position()) + 5 * i - 10;
            var y = (int) (from.y + (to.y - from.y) * state.position()) - 8 * i - 12;
            var facingLeft = (to.x < from.x) != state.isReturning();
            TruckPainter.paint(g, x, y, facingLeft, !state.isReturning());
        }
    }
}
