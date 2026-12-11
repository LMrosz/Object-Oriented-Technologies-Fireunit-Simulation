package station;

import model.Location;
import java.util.List;

/** Dane jednostek podległych SKKM; współrzędne z OpenStreetMap. */
public class KrakowStations {

    public static StationCollection create() {
        return new StationCollection(List.of(
                station("JRG-1", 50.05994, 19.94324),        // ul. Westerplatte 19
                station("JRG-2", 50.03352, 19.93584),        // ul. Rzemieślnicza 10
                station("JRG-3", 50.07562, 19.88728),        // ul. Zarzecze 106
                station("JRG-4", 50.03759, 20.00572),        // ul. Obrońców Modlina 2
                station("JRG-5", 50.09173, 19.92001),        // ul. Kazimierza Wyki 3
                station("JRG-6", 50.01594, 20.01567),        // ul. Aleksandry 2
                station("JRG-7", 50.09412, 19.97739),        // ul. Rozrywka 26
                station("JRG SA PSP", 50.07735, 20.03302),   // os. Zgody 18
                station("JRG Skawina", 49.96832, 19.79933),  // ul. Piłsudskiego, Skawina
                station("LSP Balice", 50.07308, 19.78584))); // lotnisko Kraków-Balice
    }

    private static FireStation station(String name, double lat, double lon) {
        return new FireStation(name, new Location(lat, lon));
    }
}
