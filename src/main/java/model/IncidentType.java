package model;

/** Rodzaj zdarzenia i liczba samochodów, które trzeba do niego wysłać. */
public enum IncidentType {
    PZ(3),  // pożar
    MZ(2),  // miejscowe zagrożenie
    AF(0);  // alarm fałszywy - rozpoznawany dopiero po dojeździe

    private final int vehicles;

    IncidentType(int vehicles) {
        this.vehicles = vehicles;
    }

    public int vehicles() {
        return vehicles;
    }
}
