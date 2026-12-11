package vehicle;

import model.Incident;
import model.IncidentType;
import model.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {

    private final Vehicle vehicle = new Vehicle();

    /** Dojazd 3 kroki, działania 5, powrót 2. */
    private static Incident incident(boolean falseAlarm) {
        return new Incident(1, IncidentType.MZ, new Location(50, 20), 0, 3, 5, 2, falseAlarm);
    }

    /** Symbole stanów w kolejnych krokach, np. "DDDAAAAAPPW". */
    private String history(int steps) {
        var result = new StringBuilder();
        for (var i = 0; i < steps; i++) {
            result.append(vehicle.state().symbol());
            vehicle.update();
        }
        return result.toString();
    }

    @Test
    void newVehicleIsFree() {
        assertTrue(vehicle.state().isFree());
        assertNull(vehicle.state().incident());
    }

    @Test
    void freeVehicleStaysFree() {
        assertEquals("WWW", history(3));
    }

    @Test
    void dispatchedVehicleIsBusy() {
        var incident = incident(false);
        vehicle.dispatch(incident);

        assertFalse(vehicle.state().isFree());
        assertSame(incident, vehicle.state().incident());
    }

    @Test
    void goesThroughAllStatesAndBecomesFree() {
        vehicle.dispatch(incident(false));

        assertEquals("DDDAAAAAPPW", history(11));
    }

    @Test
    void falseAlarmReturnsWithoutAction() {
        vehicle.dispatch(incident(true));

        assertEquals("DDDPPW", history(6));
    }

    @Test
    void busyVehicleCannotBeDispatched() {
        vehicle.dispatch(incident(false));
        history(9); // powrót - nadal zajęty

        assertThrows(IllegalStateException.class, () -> vehicle.dispatch(incident(false)));
    }

    @Test
    void positionGoesToIncidentAndBack() {
        vehicle.dispatch(incident(false));
        assertEquals(0, vehicle.state().position(), 1e-9);
        history(3);
        assertEquals(1, vehicle.state().position(), 1e-9);
        history(5);
        assertTrue(vehicle.state().isReturning());
        history(1);
        assertEquals(0.5, vehicle.state().position(), 1e-9);
    }
}
