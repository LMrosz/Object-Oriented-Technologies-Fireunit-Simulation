package ui;

import dispatch.NearestStationStrategy;
import org.junit.jupiter.api.Test;
import simulation.Simulation;
import station.KrakowStations;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Rysowanie sprawdzamy na obrazku w pamięci, bez otwierania okna. */
class MapPanelTest {

    private static BufferedImage paint(Simulation simulation) {
        var panel = new MapPanel(simulation);
        panel.setSize(panel.getPreferredSize());
        var image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        return image;
    }

    private static boolean contains(BufferedImage image, Color color) {
        for (var x = 0; x < image.getWidth(); x++) {
            for (var y = 0; y < image.getHeight(); y++) {
                if (image.getRGB(x, y) == color.getRGB()) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    void trucksAppearOnlyAfterDispatch() {
        var simulation = new Simulation(
                KrakowStations.create(), new NearestStationStrategy(), new Random(7), line -> { });
        var truckRed = new Color(200, 30, 30);
        assertFalse(contains(paint(simulation), truckRed));

        simulation.newIncident();

        assertTrue(contains(paint(simulation), truckRed));
    }
}
