package simulation;

import dispatch.DispatchCenter;
import dispatch.DispatchStrategy;
import model.Incident;
import station.FireStation;
import station.StationCollection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class Simulation {

    // odstęp między zgłoszeniami: 1-5 s
    private static final int MIN_GAP_TICKS = IncidentGenerator.TICKS_PER_SECOND;
    private static final int MAX_GAP_TICKS = 5 * IncidentGenerator.TICKS_PER_SECOND;

    private final StationCollection stations;
    private final DispatchCenter center;
    private final IncidentGenerator generator;
    private final Random random;
    private final Consumer<String> log;
    private final List<Incident> activeIncidents = new ArrayList<>();
    private int tick;
    private int nextIncidentTick = MIN_GAP_TICKS;

    public Simulation(StationCollection stations, DispatchStrategy strategy,
                      Random random, Consumer<String> output) {
        this.stations = stations;
        this.random = random;
        this.generator = new IncidentGenerator(random);
        this.log = message -> output.accept(String.format("[%6.1f s] %s", seconds(), message));
        this.center = new DispatchCenter(stations, strategy, log);
    }

    /** Jeden krok = 0,1 s. */
    public void step() {
        tick++;
        stations.forEach(FireStation::step);
        reportProgress();
        if (tick >= nextIncidentTick) {
            newIncident();
            nextIncidentTick = tick + random.nextInt(MIN_GAP_TICKS, MAX_GAP_TICKS + 1);
        }
    }

    public void newIncident() {
        var incident = generator.generate(tick);
        if (center.dispatch(incident) > 0) {
            activeIncidents.add(incident);
        }
    }

    private void reportProgress() {
        for (var incident : activeIncidents) {
            var age = tick - incident.createdTick();
            if (age == incident.travelTicks()) {
                log.accept("Zdarzenie #" + incident.id()
                        + (incident.falseAlarm() ? " - alarm fałszywy, powrót" : " - dojazd, działania"));
            }
            if (age == incident.totalTicks()) {
                log.accept("Zdarzenie #" + incident.id() + " - samochody wróciły do jednostek");
            }
        }
        activeIncidents.removeIf(incident -> tick - incident.createdTick() >= incident.totalTicks());
    }

    public double seconds() {
        return (double) tick / IncidentGenerator.TICKS_PER_SECOND;
    }

    public int tick() {
        return tick;
    }

    public StationCollection stations() {
        return stations;
    }

    public List<Incident> activeIncidents() {
        return activeIncidents;
    }
}
