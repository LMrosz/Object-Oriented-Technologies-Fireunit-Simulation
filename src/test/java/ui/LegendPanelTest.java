package ui;

import model.IncidentType;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LegendPanelTest {

    @Test
    void showsColorOfEveryIncidentType() {
        var legend = new LegendPanel();
        legend.setSize(legend.getPreferredSize());
        var image = new BufferedImage(legend.getWidth(), legend.getHeight(), BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        legend.paint(graphics);
        graphics.dispose();

        for (var type : IncidentType.values()) {
            var color = MapPanel.colorOf(type).getRGB();
            var found = false;
            for (var x = 0; x < image.getWidth(); x++) {
                for (var y = 0; y < image.getHeight(); y++) {
                    found |= image.getRGB(x, y) == color;
                }
            }
            assertTrue(found, "brak koloru dla " + type);
        }
    }
}
