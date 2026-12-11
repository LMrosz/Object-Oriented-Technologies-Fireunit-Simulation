package station;

import model.Location;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class StationCollectionTest {

    private final FireStation first = new FireStation("A", new Location(50, 20));
    private final FireStation second = new FireStation("B", new Location(50, 20));

    @Test
    void iteratorReturnsStationsInOrder() {
        var iterator = new StationCollection(List.of(first, second)).iterator();

        assertTrue(iterator.hasNext());
        assertSame(first, iterator.next());
        assertSame(second, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void nextAfterLastElementThrows() {
        var iterator = new StationCollection(List.of()).iterator();

        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    void everyIteratorStartsFromTheBeginning() {
        var collection = new StationCollection(List.of(first, second));
        collection.iterator().next();

        assertSame(first, collection.iterator().next());
    }

    @Test
    void laterChangesOfSourceListAreIgnored() {
        var source = new ArrayList<>(List.of(first));
        var collection = new StationCollection(source);
        source.clear();

        assertTrue(collection.iterator().hasNext());
    }

    @Test
    void krakowHasTenStationsWithFiveVehicles() {
        var names = new ArrayList<String>();
        for (var station : KrakowStations.create()) {
            names.add(station.name());
            assertEquals(5, station.vehicles().size());
        }

        assertEquals(10, names.stream().distinct().count());
    }
}
