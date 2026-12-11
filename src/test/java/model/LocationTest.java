package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocationTest {

    private final Location rynek = new Location(50.0617, 19.9373);
    private final Location lotnisko = new Location(50.0731, 19.7858);

    @Test
    void distanceToItselfIsZero() {
        assertEquals(0, rynek.distanceKm(rynek), 1e-9);
    }

    @Test
    void distanceIsSymmetric() {
        assertEquals(rynek.distanceKm(lotnisko), lotnisko.distanceKm(rynek), 1e-9);
    }

    @Test
    void oneDegreeOfLatitudeIsAbout111Km() {
        assertEquals(111.2, new Location(50, 20).distanceKm(new Location(51, 20)), 0.1);
    }
}
