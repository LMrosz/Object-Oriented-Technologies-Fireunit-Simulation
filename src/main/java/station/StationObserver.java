package station;

import model.Incident;

/** Wzorzec Obserwator - ktoś, kogo SKKM powiadamia o zdarzeniu. */
public interface StationObserver {

    /**
     * @param incident     zgłoszone zdarzenie
     * @param vehicleCount ile samochodów ma wysłać ten obserwator (0 = tylko informacja)
     */
    void update(Incident incident, int vehicleCount);
}
