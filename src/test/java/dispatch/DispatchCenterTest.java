package dispatch;

import model.Incident;
import model.IncidentType;
import model.Location;
import org.junit.jupiter.api.Test;
import station.FireStation;
import station.StationCollection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DispatchCenterTest {

    private final Location target = new Location(50.00, 20.00);
    private final FireStation near = new FireStation("blisko", new Location(50.01, 20.00));
    private final FireStation middle = new FireStation("srednio", new Location(50.05, 20.00));
    private final FireStation far = new FireStation("daleko", new Location(50.10, 20.00));

    private final List<String> log = new ArrayList<>();
    // kolejność w kolekcji celowo inna niż kolejność odległości
    private final DispatchCenter center = new DispatchCenter(
            new StationCollection(List.of(far, near, middle)), new NearestStationStrategy(), log::add);

    private Incident incident(IncidentType type) {
        return new Incident(1, type, target, 0, 3, 5, 2, false);
    }

    @Test
    void strategyOrdersStationsByDistance() {
        var order = new NearestStationStrategy().order(List.of(far, near, middle), target);

        assertEquals(List.of(near, middle, far), order);
    }

    @Test
    void fireGetsThreeVehiclesFromNearestStation() {
        assertEquals(3, center.dispatch(incident(IncidentType.PZ)));

        assertEquals(2, near.freeVehicles());
        assertEquals(5, middle.freeVehicles());
    }

    @Test
    void localThreatGetsTwoVehicles() {
        assertEquals(2, center.dispatch(incident(IncidentType.MZ)));

        assertEquals(3, near.freeVehicles());
    }

    @Test
    void missingVehiclesComeFromNextStation() {
        center.dispatch(incident(IncidentType.PZ));
        center.dispatch(incident(IncidentType.PZ));

        assertEquals(0, near.freeVehicles());
        assertEquals(4, middle.freeVehicles());
        assertEquals(5, far.freeVehicles());
    }

    @Test
    void sendsOnlyAvailableVehiclesAndLogsShortage() {
        for (var i = 0; i < 4; i++) {
            center.dispatch(incident(IncidentType.PZ));
        }
        center.dispatch(incident(IncidentType.MZ)); // zostaje 1 z 15

        assertEquals(1, center.dispatch(incident(IncidentType.PZ)));
        assertTrue(log.getLast().contains("brakuje samochodów: 2"));
        assertEquals(0, center.dispatch(incident(IncidentType.MZ)));
    }

    @Test
    void removedObserverDoesNotGetVehiclesAssigned() {
        center.removeObserver(near);

        assertEquals(3, center.dispatch(incident(IncidentType.PZ)));
        assertEquals(5, near.freeVehicles());
        assertEquals(2, middle.freeVehicles());
    }

    @Test
    void allObserversAreNotified() {
        var received = new ArrayList<Integer>();
        center.addObserver((incident, vehicleCount) -> received.add(vehicleCount));

        center.notifyObservers(incident(IncidentType.PZ), Map.of(near, 3));

        assertEquals(List.of(0), received); // poza przydziałem: sama informacja
        assertEquals(2, near.freeVehicles());
    }

    @Test
    void strategyCanBeReplaced() {
        center.setStrategy((stations, location) -> List.of(far, middle, near));

        center.dispatch(incident(IncidentType.PZ));

        assertEquals(2, far.freeVehicles());
        assertEquals(5, near.freeVehicles());
    }
}
