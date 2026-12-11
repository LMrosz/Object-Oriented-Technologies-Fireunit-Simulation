package simulation;

import model.Incident;
import model.IncidentType;
import model.Location;

import java.util.Random;

/** Losuje zgłoszenia: rodzaj, położenie w zadanym prostokącie i czasy działań. */
public class IncidentGenerator {

    public static final int TICKS_PER_SECOND = 10;

    // Prostokąt z polecenia (przeciwległe wierzchołki)
    public static final Location NORTH_WEST = new Location(50.154564013341734, 19.688292482742394);
    public static final Location SOUTH_EAST = new Location(49.95855025648944, 20.02470275868903);

    private static final double FIRE_PROBABILITY = 0.3;
    private static final double FALSE_ALARM_PROBABILITY = 0.05;

    private final Random random;
    private int nextId = 1;

    public IncidentGenerator(Random random) {
        this.random = random;
    }

    public Incident generate(int tick) {
        var type = random.nextDouble() < FIRE_PROBABILITY ? IncidentType.PZ : IncidentType.MZ;
        var location = new Location(
                random.nextDouble(SOUTH_EAST.lat(), NORTH_WEST.lat()),
                random.nextDouble(NORTH_WEST.lon(), SOUTH_EAST.lon()));
        return new Incident(nextId++, type, location, tick,
                randomTicks(0, 3),    // dojazd
                randomTicks(5, 25),   // działania
                randomTicks(0, 3),    // powrót
                random.nextDouble() < FALSE_ALARM_PROBABILITY);
    }

    /** Losowy czas z przedziału [min, max] sekund, wyrażony w krokach (co najmniej 1). */
    private int randomTicks(int minSeconds, int maxSeconds) {
        var ticks = random.nextInt(minSeconds * TICKS_PER_SECOND, maxSeconds * TICKS_PER_SECOND + 1);
        return Math.max(1, ticks);
    }
}
