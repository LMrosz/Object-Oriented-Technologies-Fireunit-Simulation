package station;

import model.Incident;
import model.Location;
import vehicle.Vehicle;

import java.util.List;
import java.util.stream.Stream;

/** Jednostka ratowniczo-gaśnicza - konkretny obserwator. */
public class FireStation implements StationObserver {

    private static final int VEHICLE_COUNT = 5;

    private final String name;
    private final Location location;
    private final List<Vehicle> vehicles = Stream.generate(Vehicle::new).limit(VEHICLE_COUNT).toList();

    public FireStation(String name, Location location) {
        this.name = name;
        this.location = location;
    }

    @Override
    public void update(Incident incident, int vehicleCount) {
        vehicles.stream()
                .filter(vehicle -> vehicle.state().isFree())
                .limit(vehicleCount)
                .forEach(vehicle -> vehicle.dispatch(incident));
    }

    /** Krok symulacji dla wszystkich samochodów jednostki. */
    public void step() {
        vehicles.forEach(Vehicle::update);
    }

    public int freeVehicles() {
        return (int) vehicles.stream().filter(vehicle -> vehicle.state().isFree()).count();
    }

    public String name() {
        return name;
    }

    public Location location() {
        return location;
    }

    public List<Vehicle> vehicles() {
        return vehicles;
    }
}
