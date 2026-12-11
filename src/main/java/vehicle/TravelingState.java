package vehicle;

import model.Incident;

/** Dojazd na miejsce zdarzenia. */
public class TravelingState implements VehicleState {

    private final Incident incident;
    private int elapsed;

    public TravelingState(Incident incident) {
        this.incident = incident;
    }

    @Override
    public void update(Vehicle vehicle) {
        if (++elapsed >= incident.travelTicks()) {
            // alarm fałszywy: od razu powrót, bez działań
            vehicle.setState(incident.falseAlarm()
                    ? new ReturningState(incident)
                    : new ActingState(incident));
        }
    }

    @Override
    public String symbol() {
        return "D";
    }

    @Override
    public Incident incident() {
        return incident;
    }

    @Override
    public double position() {
        return (double) elapsed / incident.travelTicks();
    }
}
