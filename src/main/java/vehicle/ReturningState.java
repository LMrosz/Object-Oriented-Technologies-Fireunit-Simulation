package vehicle;

import model.Incident;

/** Powrót do jednostki macierzystej; samochód nadal jest zajęty. */
public class ReturningState implements VehicleState {

    private final Incident incident;
    private int elapsed;

    public ReturningState(Incident incident) {
        this.incident = incident;
    }

    @Override
    public void update(Vehicle vehicle) {
        if (++elapsed >= incident.returnTicks()) {
            vehicle.setState(new FreeState());
        }
    }

    @Override
    public String symbol() {
        return "P";
    }

    @Override
    public Incident incident() {
        return incident;
    }

    @Override
    public double position() {
        return 1 - (double) elapsed / incident.returnTicks();
    }

    @Override
    public boolean isReturning() {
        return true;
    }
}
