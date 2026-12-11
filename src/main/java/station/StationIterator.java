package station;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/** Wzorzec Iterator - konkretny iterator po jednostkach. */
public class StationIterator implements Iterator<FireStation> {

    private final List<FireStation> stations;
    private int index;

    public StationIterator(List<FireStation> stations) {
        this.stations = stations;
    }

    @Override
    public boolean hasNext() {
        return index < stations.size();
    }

    @Override
    public FireStation next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return stations.get(index++);
    }
}
