package station;

import java.util.Iterator;
import java.util.List;

/** Wzorzec Iterator - kolekcja jednostek, która nie ujawnia, jak je przechowuje. */
public class StationCollection implements Iterable<FireStation> {

    private final List<FireStation> stations;

    public StationCollection(List<FireStation> stations) {
        this.stations = List.copyOf(stations);
    }

    @Override
    public Iterator<FireStation> iterator() {
        return new StationIterator(stations);
    }
}
