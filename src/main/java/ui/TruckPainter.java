package ui;

import java.awt.Color;
import java.awt.Graphics2D;

/** Rysuje mini wóz strażacki (ok. 28x18 px) ze środkiem w punkcie (x, y). */
public class TruckPainter {

    private static final Color BODY = new Color(200, 30, 30);

    public static void paint(Graphics2D graphics, int x, int y, boolean facingLeft, boolean beaconOn) {
        var g = (Graphics2D) graphics.create();
        g.translate(x, y);
        if (facingLeft) {
            g.scale(-1, 1);
        }

        g.setColor(BODY);
        g.fillRoundRect(-14, -5, 18, 10, 2, 2);                  // zabudowa
        g.fillRoundRect(5, -4, 9, 9, 4, 4);                      // kabina
        g.setColor(Color.WHITE);
        g.fillRect(-14, 0, 28, 2);                               // pas
        g.setColor(new Color(170, 215, 255));
        g.fillRect(9, -2, 4, 2);                                 // szyba

        g.setColor(new Color(90, 90, 90));                       // drabina
        g.drawLine(-13, -9, 2, -9);
        g.drawLine(-13, -7, 2, -7);
        for (var i = -12; i <= 1; i += 3) {
            g.drawLine(i, -9, i, -7);
        }

        g.setColor(beaconOn ? new Color(0, 110, 255) : new Color(80, 80, 110));
        g.fillRect(7, -7, 4, 3);                                 // kogut

        for (var wheelX : new int[]{-11, 5}) {
            g.setColor(new Color(30, 30, 30));
            g.fillOval(wheelX, 2, 7, 7);
            g.setColor(Color.LIGHT_GRAY);
            g.fillOval(wheelX + 2, 4, 3, 3);
        }
        g.dispose();
    }
}
