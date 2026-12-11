package vehicle;

import model.Incident;

/** Samochód - kontekst we wzorcu Stan. */
public class Vehicle {

    private VehicleState state = new FreeState();

    public void dispatch(Incident incident) {
        if (!state.isFree()) {
            throw new IllegalStateException("Można zadysponować tylko wolny samochód");
        }
        state = new TravelingState(incident);
    }

    public void update() {
        state.update(this);
    }

    public VehicleState state() {
        return state;
    }

    void setState(VehicleState state) {
        this.state = state;
    }
}
