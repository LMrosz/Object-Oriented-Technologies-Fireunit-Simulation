package vehicle;

import model.Incident;

/** Wzorzec Stan - wspólny interfejs stanów samochodu. */
public interface VehicleState {

    /** Jeden krok symulacji; stan sam decyduje o przejściu do następnego. */
    void update(Vehicle vehicle);

    /** Skrót pokazywany w panelu bocznym. */
    String symbol();

    default boolean isFree() {
        return false;
    }

    /** Zdarzenie, do którego samochód jest zadysponowany (null, gdy wolny). */
    default Incident incident() {
        return null;
    }

    /** Pozycja na trasie: 0 = jednostka, 1 = miejsce zdarzenia. */
    default double position() {
        return 0;
    }

    default boolean isReturning() {
        return false;
    }
}
