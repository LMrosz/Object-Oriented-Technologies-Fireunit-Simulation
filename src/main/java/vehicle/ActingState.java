package vehicle;

import model.Incident;

/** Działania na miejscu zdarzenia. */
public class ActingState implements VehicleState {

    private final Incident incident;
    private int elapsed;

    public ActingState(Incident incident) {
        this.incident = incident;
    }

    @Override
    public void update(Vehicle vehicle) {
        if (++elapsed >= incident.actionTicks()) {
            vehicle.setState(new ReturningState(incident));
        }
    }

    @Override
    public String symbol() {
        return "A";
    }

    @Override
    public Incident incident() {
        return incident;
    }

    @Override
    public double position() {
        return 1;
    }
}
