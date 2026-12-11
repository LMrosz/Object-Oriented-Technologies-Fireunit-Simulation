package dispatch;

import model.Location;
import station.FireStation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Konkretna strategia: od jednostki najbliższej miejsca zdarzenia. */
public class NearestStationStrategy implements DispatchStrategy {

    @Override
    public List<FireStation> order(Iterable<FireStation> stations, Location target) {
        var result = new ArrayList<FireStation>();
        stations.forEach(result::add);
        result.sort(Comparator.comparingDouble(station -> station.location().distanceKm(target)));
        return result;
    }
}
