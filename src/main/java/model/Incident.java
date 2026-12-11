package model;

/**
 * Zgłoszone zdarzenie. Czasy (w krokach symulacji) i wynik rozpoznania są losowane raz,
 * dzięki czemu wszystkie samochody wysłane do zdarzenia zachowują się tak samo.
 */
public record Incident(int id, IncidentType type, Location location, int createdTick,
                       int travelTicks, int actionTicks, int returnTicks, boolean falseAlarm) {

    /** Rodzaj znany w danym kroku: po dojeździe zdarzenie może okazać się alarmem fałszywym. */
    public IncidentType typeAt(int tick) {
        return falseAlarm && tick - createdTick >= travelTicks ? IncidentType.AF : type;
    }

    /** Czas od wyjazdu do powrotu samochodów. */
    public int totalTicks() {
        return travelTicks + (falseAlarm ? 0 : actionTicks) + returnTicks;
    }
}
