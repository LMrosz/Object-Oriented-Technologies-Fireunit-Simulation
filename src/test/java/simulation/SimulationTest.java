package simulation;

import dispatch.NearestStationStrategy;
import org.junit.jupiter.api.Test;
import station.KrakowStations;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {

    private final List<String> log = new ArrayList<>();
    private final Simulation simulation =
            new Simulation(KrakowStations.create(), new NearestStationStrategy(), new Random(7), log::add);

    private void steps(int count) {
        for (var i = 0; i < count; i++) {
            simulation.step();
        }
    }

    private int busyVehicles() {
        var busy = 0;
        for (var station : simulation.stations()) {
            busy += station.vehicles().size() - station.freeVehicles();
        }
        return busy;
    }

    @Test
    void firstIncidentComesAfterOneSecond() {
        steps(9);
        assertEquals(0, busyVehicles());

        steps(1);
        assertTrue(busyVehicles() >= 2);
        assertEquals(1.0, simulation.seconds(), 1e-9);
    }

    @Test
    void manualIncidentIsDispatchedAndLogged() {
        simulation.newIncident();

        assertEquals(1, simulation.activeIncidents().size());
        assertEquals(simulation.activeIncidents().getFirst().type().vehicles(), busyVehicles());
        assertTrue(log.getFirst().contains("Zgłoszenie #1"));
        assertTrue(log.getFirst().startsWith("["));
    }

    @Test
    void finishedIncidentDisappears() {
        simulation.newIncident();
        var incident = simulation.activeIncidents().getFirst();

        steps(incident.totalTicks());

        assertFalse(simulation.activeIncidents().contains(incident));
        assertTrue(log.stream().anyMatch(line -> line.contains("#1 - samochody wróciły")));
    }

    @Test
    void busyVehiclesBelongToActiveIncidents() {
        for (var i = 0; i < 6_000; i++) { // 10 minut
            simulation.step();
            for (var station : simulation.stations()) {
                for (var vehicle : station.vehicles()) {
                    var incident = vehicle.state().incident();
                    assertTrue(incident == null || simulation.activeIncidents().contains(incident));
                }
            }
        }
    }
}
