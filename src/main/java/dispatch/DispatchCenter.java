package dispatch;

import model.Incident;
import station.StationCollection;
import station.StationObserver;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * SKKM - podmiot obserwowany (Obserwator) oraz kontekst strategii dysponowania (Strategia).
 */
public class DispatchCenter {

    private final StationCollection stations;
    private final List<StationObserver> observers = new ArrayList<>();
    private final Consumer<String> log;
    private DispatchStrategy strategy;

    public DispatchCenter(StationCollection stations, DispatchStrategy strategy, Consumer<String> log) {
        this.stations = stations;
        this.strategy = strategy;
        this.log = log;
        stations.forEach(this::addObserver);
    }

    public void setStrategy(DispatchStrategy strategy) {
        this.strategy = strategy;
    }

    public void addObserver(StationObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(StationObserver observer) {
        observers.remove(observer);
    }

    public void notifyObserver(StationObserver observer, Incident incident, int vehicleCount) {
        observer.update(incident, vehicleCount);
    }

    /** Powiadamia wszystkie jednostki; te spoza przydziału dostają 0 samochodów. */
    public void notifyObservers(Incident incident, Map<StationObserver, Integer> assignment) {
        observers.forEach(observer ->
                notifyObserver(observer, incident, assignment.getOrDefault(observer, 0)));
    }

    /** Obsługuje zgłoszenie i zwraca liczbę wysłanych samochodów. */
    public int dispatch(Incident incident) {
        var assignment = new LinkedHashMap<StationObserver, Integer>();
        var description = new ArrayList<String>();
        var missing = incident.type().vehicles();

        // iterator po jednostkach w kolejności wyznaczonej przez strategię
        var iterator = new StationCollection(strategy.order(stations, incident.location())).iterator();
        while (missing > 0 && iterator.hasNext()) {
            var station = iterator.next();
            var count = Math.min(missing, station.freeVehicles());
            if (count > 0 && observers.contains(station)) {
                assignment.put(station, count);
                description.add(station.name() + " x" + count);
                missing -= count;
            }
        }

        notifyObservers(incident, assignment);

        var sent = incident.type().vehicles() - missing;
        log.accept("Zgłoszenie #" + incident.id() + " " + incident.type()
                + (sent > 0 ? " - wyjazd: " + String.join(", ", description) : "")
                + (missing > 0 ? " - brakuje samochodów: " + missing : ""));
        return sent;
    }
}
