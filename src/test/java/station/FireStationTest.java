package station;

import model.Incident;
import model.IncidentType;
import model.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FireStationTest {

    private final FireStation station = new FireStation("T", new Location(50, 20));
    private final Incident incident =
            new Incident(1, IncidentType.PZ, new Location(50, 20), 0, 1, 1, 1, false);

    @Test
    void hasFiveFreeVehicles() {
        assertEquals(5, station.vehicles().size());
        assertEquals(5, station.freeVehicles());
    }

    @Test
    void sendsRequestedNumberOfVehicles() {
        station.update(incident, 3);

        assertEquals(2, station.freeVehicles());
    }

    @Test
    void zeroVehiclesIsOnlyInformation() {
        station.update(incident, 0);

        assertEquals(5, station.freeVehicles());
    }

    @Test
    void sendsOnlyFreeVehicles() {
        station.update(incident, 4);
        station.update(incident, 3);

        assertEquals(0, station.freeVehicles());
    }

    @Test
    void vehiclesAreFreeAfterReturn() {
        station.update(incident, 3);
        for (var i = 0; i < incident.totalTicks(); i++) {
            station.step();
        }

        assertEquals(5, station.freeVehicles());
    }
}
