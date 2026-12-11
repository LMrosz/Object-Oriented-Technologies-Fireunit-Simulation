package dispatch;

import model.Location;
import station.FireStation;

import java.util.List;

/** Wzorzec Strategia - w jakiej kolejności brać jednostki do zdarzenia. */
public interface DispatchStrategy {

    List<FireStation> order(Iterable<FireStation> stations, Location target);
}
