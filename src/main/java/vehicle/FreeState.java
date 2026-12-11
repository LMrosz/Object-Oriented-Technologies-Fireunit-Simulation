package vehicle;

/** Samochód wolny, stoi w jednostce. */
public class FreeState implements VehicleState {

    @Override
    public void update(Vehicle vehicle) {
        // wolny samochód czeka na dyspozycję
    }

    @Override
    public String symbol() {
        return "W";
    }

    @Override
    public boolean isFree() {
        return true;
    }
}
