package ui;

import dispatch.NearestStationStrategy;
import simulation.IncidentGenerator;
import simulation.Simulation;
import station.KrakowStations;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.Random;

/** Okno aplikacji: mapa, stany samochodów i log. */
public class MainWindow extends JFrame {

    private final JTextArea logArea = new JTextArea(6, 80);
    private final JTextArea statusArea = new JTextArea(12, 24);
    private final Simulation simulation =
            new Simulation(KrakowStations.create(), new NearestStationStrategy(), new Random(), this::appendLog);
    private final MapPanel map = new MapPanel(simulation);
    private final Timer timer = new Timer(1000 / IncidentGenerator.TICKS_PER_SECOND, event -> {
        simulation.step();
        refresh();
    });

    public MainWindow() {
        super("SKKM Kraków - symulacja dysponowania sił PSP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        logArea.setEditable(false);
        statusArea.setEditable(false);
        statusArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        statusArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // prawa kolumna: stany samochodów, a pod nimi legenda
        var sidebar = new JPanel(new BorderLayout());
        sidebar.add(statusArea, BorderLayout.CENTER);
        sidebar.add(new LegendPanel(), BorderLayout.SOUTH);

        add(map, BorderLayout.CENTER);
        add(sidebar, BorderLayout.EAST);
        add(new JScrollPane(logArea), BorderLayout.SOUTH);

        refresh();
        pack();
        setLocationRelativeTo(null);
        timer.start();   // symulacja rusza razem z programem
    }

    private void refresh() {
        var text = new StringBuilder(String.format("Czas: %.1f s%n%n", simulation.seconds()));
        for (var station : simulation.stations()) {
            text.append(String.format("%-12s", station.name()));
            station.vehicles().forEach(vehicle -> text.append(' ').append(vehicle.state().symbol()));
            text.append('\n');
        }
        text.append("\nW - wolny\nD - dojazd\nA - działania\nP - powrót");
        statusArea.setText(text.toString());
        map.repaint();
    }

    private void appendLog(String line) {
        logArea.append(line + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
}
