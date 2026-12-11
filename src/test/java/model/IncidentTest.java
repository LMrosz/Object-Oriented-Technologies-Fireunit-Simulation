package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncidentTest {

    /** Zgłoszenie z kroku 100: dojazd 3, działania 50, powrót 2. */
    private static Incident fire(boolean falseAlarm) {
        return new Incident(1, IncidentType.PZ, new Location(50, 20), 100, 3, 50, 2, falseAlarm);
    }

    @Test
    void requiredVehiclesDependOnType() {
        assertEquals(3, IncidentType.PZ.vehicles());
        assertEquals(2, IncidentType.MZ.vehicles());
        assertEquals(0, IncidentType.AF.vehicles());
    }

    @Test
    void falseAlarmIsKnownOnlyAfterArrival() {
        assertEquals(IncidentType.PZ, fire(true).typeAt(102));
        assertEquals(IncidentType.AF, fire(true).typeAt(103));
    }

    @Test
    void realIncidentKeepsItsType() {
        assertEquals(IncidentType.PZ, fire(false).typeAt(130));
    }

    @Test
    void totalTimeContainsTravelActionAndReturn() {
        assertEquals(55, fire(false).totalTicks());
    }

    @Test
    void falseAlarmSkipsAction() {
        assertEquals(5, fire(true).totalTicks());
    }
}
