package simulation;

import model.Incident;
import model.IncidentType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class IncidentGeneratorTest {

    private static final int SAMPLES = 100_000;

    // stałe ziarno - testy dają zawsze ten sam wynik
    private final IncidentGenerator generator = new IncidentGenerator(new Random(1));
    private final List<Incident> incidents =
            IntStream.range(0, SAMPLES).mapToObj(generator::generate).toList();

    private double share(java.util.function.Predicate<Incident> condition) {
        return (double) incidents.stream().filter(condition).count() / SAMPLES;
    }

    @Test
    void thirtyPercentAreFiresAndSeventyLocalThreats() {
        assertEquals(0.30, share(i -> i.type() == IncidentType.PZ), 0.01);
        assertEquals(0.70, share(i -> i.type() == IncidentType.MZ), 0.01);
    }

    @Test
    void fivePercentAreFalseAlarms() {
        assertEquals(0.05, share(Incident::falseAlarm), 0.005);
    }

    @Test
    void locationsAreInsideGivenRectangle() {
        for (var incident : incidents) {
            var location = incident.location();
            assertTrue(location.lat() >= IncidentGenerator.SOUTH_EAST.lat()
                    && location.lat() <= IncidentGenerator.NORTH_WEST.lat());
            assertTrue(location.lon() >= IncidentGenerator.NORTH_WEST.lon()
                    && location.lon() <= IncidentGenerator.SOUTH_EAST.lon());
        }
    }

    @Test
    void timesAreInGivenRanges() {
        for (var incident : incidents) {
            assertTrue(incident.travelTicks() >= 1 && incident.travelTicks() <= 30);
            assertTrue(incident.actionTicks() >= 50 && incident.actionTicks() <= 250);
            assertTrue(incident.returnTicks() >= 1 && incident.returnTicks() <= 30);
        }
    }

    @Test
    void incidentsAreNumberedFromOne() {
        assertEquals(1, incidents.getFirst().id());
        assertEquals(SAMPLES, incidents.getLast().id());
    }
}
