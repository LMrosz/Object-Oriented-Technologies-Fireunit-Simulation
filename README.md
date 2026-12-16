# Laboratorium 4: Obserwator, Strategia oraz Iterator

Autor: Łukasz Mroszczak

## 1. Cel zadania

Celem było napisanie narzędzia, które symuluje dysponowanie sił Państwowej Straży Pożarnej w Krakowie. W 10 jednostkach stoi po 5 samochodów. Zgłoszenia pojawiają się losowo w prostokącie wyznaczonym punktami (50.1545, 19.6883) i (49.9585, 20.0247): 70% to miejscowe zagrożenia (MZ, 2 samochody), 30% to pożary (PZ, 3 samochody). Samochody jadą z najbliższej jednostki, a gdy jej zabraknie, brakujące dochodzą z kolejnych najbliższych. Dojazd i powrót trwają 0–3 s, działania 5–25 s, a 5% zgłoszeń to alarmy fałszywe, które wychodzą na jaw dopiero po dojeździe. Do projektu należało użyć wzorców **Obserwator**, **Strategia** i **Iterator**, a stan samochodu odwzorować wzorcem **Stan** z poprzedniego laboratorium. Interfejs jest w Swingu, a symulacja rusza razem z programem, bez przycisków.

## 2. Jak przygotowałem laboratorium

1. **Plan.** Najpierw rozpisałem plan implementacji: które klasy są potrzebne, kto jest obserwatorem, a kto obserwowanym, gdzie wchodzi strategia i gdzie iterator. Sprawdziłem plan z poleceniem punkt po punkcie.
2. **Model.** Zacząłem od klas bez zależności: `Location`, `IncidentType`, `Incident`.
3. **Samochód i jego stany.** Wzorzec Stan, bo stan samochodu (wolny, dojazd, działania, powrót) zmienia jego zachowanie.
4. **Jednostki, obserwator i iterator.** `FireStation` jako obserwator, `StationCollection` z własnym iteratorem.
5. **Dysponowanie.** `DispatchCenter` składa strategię, iterator i obserwatorów w jedno.
6. **Symulacja.** Generator zgłoszeń i pętla czasu.
7. **Interfejs Swing.** Mapa, legenda zdarzeń, panel stanów samochodów i ikonki wozów rysowane kształtami.
8. **Testy.** Po podziale kodu na pakiety napisałem 44 testy JUnit, osobno dla każdego pakietu.
9. **UML.** Diagram klas wygenerowany w PlantText (`UML/Lab4_UML.puml`).
10. **Maven.** Projekt zbudowany Mavenem, który tworzy wykonywalny plik JAR.

Całość starałem się zapisać możliwie prostym kodem Javy: rekordy, lambdy i `var`, bez własnych wątków.

## 3. Struktura pakietów

| Pakiet | Zawartość | Zależy od |
| --- | --- | --- |
| `model` | `Location`, `IncidentType`, `Incident` | niczego |
| `vehicle` | `Vehicle`, `VehicleState` i cztery stany | `model` |
| `station` | `FireStation`, `StationObserver`, `StationCollection`, `StationIterator`, `KrakowStations` | `model`, `vehicle` |
| `dispatch` | `DispatchCenter`, `DispatchStrategy`, `NearestStationStrategy` | `model`, `station` |
| `simulation` | `Simulation`, `IncidentGenerator` | `model`, `station`, `dispatch` |
| `ui` | `MainWindow`, `MapPanel`, `LegendPanel`, `TruckPainter` | pozostałych |

Zależności idą tylko w jedną stronę, a od `ui` nie zależy żaden inny pakiet, więc logikę można testować bez okna.

![Diagram UML](UML/Lab4_UML.png)

## 4. Wzorzec Obserwator

Wzorzec Obserwator zastosowałem do powiadamiania jednostek o zgłoszeniu. Stanowisko kierowania zna jednostki tylko jako `StationObserver`.

| Rola we wzorcu | Klasa | Zadanie |
| --- | --- | --- |
| Subject | `DispatchCenter` | `addObserver`, `removeObserver`, `notifyObserver`, `notifyObservers` |
| Observer | `StationObserver` | Interfejs z jedną metodą `update(incident, vehicleCount)` |
| ConcreteObserver | `FireStation` | Wysyła tyle wolnych samochodów, ile jej przydzielono |

Powiadamiani są wszyscy obserwatorzy. Jednostki, które nie biorą udziału w zgłoszeniu, dostają liczbę 0, czyli samą informację o zdarzeniu. Metodę zbiorczą nazwałem `notifyObservers`, bo `notifyAll()` jest w Javie zajęte przez klasę `Object`.

```java
public void update(Incident incident, int vehicleCount) {
    vehicles.stream()
            .filter(vehicle -> vehicle.state().isFree())
            .limit(vehicleCount)
            .forEach(vehicle -> vehicle.dispatch(incident));
}
```

Obserwator jest interfejsem, który dostaje cały obiekt zdarzenia. Nie odtwarzałem metody `update(byte[])` z diagramu w instrukcji, bo przekazywanie tablicy bajtów zmuszałoby do pakowania i rozpakowywania zgłoszenia.

## 5. Wzorzec Strategia

Wzorzec Strategia zastosowałem do wyboru kolejności jednostek, z których biorę samochody.

| Rola we wzorcu | Klasa | Zadanie |
| --- | --- | --- |
| Context | `DispatchCenter` | Trzyma strategię (`setStrategy`) i z niej korzysta |
| Strategy | `DispatchStrategy` | `order(stations, target)` zwraca jednostki w kolejności użycia |
| ConcreteStrategy | `NearestStationStrategy` | Sortuje jednostki rosnąco według odległości od zdarzenia |

```java
result.sort(Comparator.comparingDouble(station -> station.location().distanceKm(target)));
```

Odległość liczy `Location.distanceKm()` wzorem haversine, czyli w linii prostej po powierzchni Ziemi, nie po drogach. Strategię da się wymienić w trakcie działania. Dowodzi tego test `strategyCanBeReplaced`, w którym strategia zwraca jednostki w odwrotnej kolejności.

## 6. Wzorzec Iterator

Wzorzec Iterator zastosowałem do przechodzenia po jednostkach bez ujawniania, że w środku jest lista.

| Rola we wzorcu | Klasa | Zadanie |
| --- | --- | --- |
| Aggregate | `Iterable<FireStation>` | Interfejs z biblioteki Javy |
| ConcreteAggregate | `StationCollection` | Niezmienna kolekcja jednostek (`List.copyOf`), `iterator()` zwraca nowy iterator |
| Iterator | `Iterator<FireStation>` | Interfejs z biblioteki Javy |
| ConcreteIterator | `StationIterator` | `hasNext()` i `next()` z polem `index` |

Ponieważ kolekcja implementuje `Iterable`, działa z nią także pętla `for` i `forEach`. Każde wywołanie `iterator()` daje osobny obiekt, więc dwa przejścia po kolekcji sobie nie przeszkadzają.

## 7. Wzorzec Stan

Stan samochodu opisuje wzorzec znany z poprzedniego laboratorium.

| Rola we wzorcu | Klasa | Symbol |
| --- | --- | --- |
| Context | `Vehicle` | |
| State | `VehicleState` | |
| ConcreteState | `FreeState` | W (wolny) |
| ConcreteState | `TravelingState` | D (dojazd) |
| ConcreteState | `ActingState` | A (działania) |
| ConcreteState | `ReturningState` | P (powrót) |

Przejścia: wolny → dojazd → działania → powrót → wolny. Przy alarmie fałszywym samochód po dojeździe od razu wraca. Przejście wykonuje sam stan, a `Vehicle` tylko wywołuje `state.update(this)`:

```java
public void update(Vehicle vehicle) {
    if (++elapsed >= incident.travelTicks()) {
        vehicle.setState(incident.falseAlarm()
                ? new ReturningState(incident)
                : new ActingState(incident));
    }
}
```

Metoda `setState` jest pakietowa, więc zmienić stan może tylko pakiet `vehicle`. Zajętego samochodu nie da się zadysponować ponownie, bo `Vehicle.dispatch` rzuca wyjątek.

## 8. Jak działa dysponowanie

Wszystkie trzy wzorce spotykają się w `DispatchCenter.dispatch()`:

```java
var missing = incident.type().vehicles();
var iterator = new StationCollection(strategy.order(stations, incident.location())).iterator();
while (missing > 0 && iterator.hasNext()) {
    var station = iterator.next();
    var count = Math.min(missing, station.freeVehicles());
    if (count > 0 && observers.contains(station)) {
        assignment.put(station, count);
        missing -= count;
    }
}
notifyObservers(incident, assignment);
```

1. Strategia układa jednostki od najbliższej.
2. Iterator przechodzi po nich po kolei.
3. Z każdej bierze `min(brakujące, wolne)`. Jeśli w najbliższej jest 1 wolny samochód, a potrzeba 3, pozostałe 2 przyjdą z następnych.
4. Obserwatorzy dostają przydział i wysyłają samochody.

Gdy samochodów zabraknie we wszystkich jednostkach, jadą te, które są, a brak trafia do logu.

## 9. Symulacja i czas

- **Czas** liczony jest w krokach: 1 krok = 0,1 s. Jeden `javax.swing.Timer` co 100 ms wywołuje `Simulation.step()`, więc nie ma własnych wątków i nie trzeba niczego synchronizować.
- **Losowanie zgłoszeń** robi `IncidentGenerator`: rodzaj (30% PZ), położenie w prostokącie, czasy dojazdu, działań i powrotu oraz alarm fałszywy (5%). Wszystko jest losowane raz przy tworzeniu zdarzenia, więc wszystkie samochody jadące do niego dojeżdżają, działają i wracają jednocześnie. `Random` jest przekazywany z zewnątrz, dlatego testy ze stałym ziarnem są powtarzalne.
- **Nowe zgłoszenie** pojawia się co 1–5 s.
- **Alarm fałszywy** zna `Incident` od początku, ale `typeAt(tick)` ujawnia go dopiero po upływie czasu dojazdu.
- **Prędkość samochodu** nie jest stała. Czas dojazdu jest losowy (0–3 s), a ikonka jedzie po odcinku jednostka–zdarzenie, więc prędkość wynika z długości odcinka i wylosowanego czasu.

## 10. Interfejs graficzny

- `MapPanel` rysuje prostokąt obszaru, trasy, zdarzenia (kolor zależy od rodzaju), jednostki i jadące samochody. `toPoint()` przelicza współrzędne geograficzne na piksele proporcjonalnie do prostokąta z polecenia.
- `TruckPainter` rysuje samochód z prostych kształtów. Odwraca go, gdy jedzie w lewo, i zapala kogut w drodze na zdarzenie.
- `LegendPanel` objaśnia znaczenie kolorów zdarzeń (PZ, MZ, AF), jednostek i samochodów. Liczbę samochodów bierze z `IncidentType`, więc nie rozjedzie się z logiką.
- `MainWindow` składa całość: mapa w środku, po prawej stany samochodów i legenda, na dole log zdarzeń.

Współrzędne jednostek (7 JRG, JRG Szkoły Aspirantów PSP, JRG Skawina i LSP Balice) wziąłem z OpenStreetMap i zapisałem w `KrakowStations`.

## 11. Zasady SOLID

| Zasada | Jak jest w projekcie |
| --- | --- |
| S, jedna odpowiedzialność | `Simulation` pilnuje czasu, `DispatchCenter` decyduje, kto jedzie, `MapPanel` tylko rysuje |
| O, otwarte na rozszerzenia | Nowy sposób dysponowania to nowa klasa `DispatchStrategy`, bez zmian w `DispatchCenter` |
| L, podstawianie | `Vehicle` działa z każdym `VehicleState` tak samo |
| I, małe interfejsy | `StationObserver` i `DispatchStrategy` mają po jednej metodzie |
| D, zależność od abstrakcji | `DispatchCenter` zależy od `DispatchStrategy` i `StationObserver`, ale liczbę wolnych samochodów pobiera z konkretnej klasy `FireStation` |

## 12. Testy

Projekt ma 44 testy JUnit 5, które sprawdzają m.in.: odległości, liczbę samochodów dla rodzaju zdarzenia, przejścia między stanami, wysyłanie tylko wolnych samochodów, iterator, dobieranie brakujących samochodów z kolejnej jednostki, wymianę strategii, prawdopodobieństwa i obszar losowania oraz przebieg symulacji w czasie.

## 13. Przyjęte założenia

- Zgłoszenie to zawsze PZ albo MZ, a alarm fałszywy wychodzi na jaw po dojeździe.
- Gdy brakuje samochodów, jadą dostępne. Nie ma kolejki oczekujących zgłoszeń.
- Czas dojazdu jest losowy i nie zależy od odległości. Odległość decyduje tylko o wyborze jednostki.
- Jednostka Szkoły Aspirantów leży tuż za prostokątem z polecenia, a zdarzenia są losowane wewnątrz niego.

## 14. Wnioski

- Wzorzec Obserwator rozdzielił stanowisko kierowania od jednostek. `DispatchCenter` zna tylko interfejs `StationObserver`, więc może powiadamiać dowolnych odbiorców.
- Wzorzec Strategia pozwolił wyodrębnić wybór jednostek. Nowy sposób dysponowania wymaga tylko nowej klasy.
- Wzorzec Iterator ukrył sposób przechowywania jednostek, a przechodzenie po nich wygląda tak samo dla kolekcji własnej i standardowej.
- Wzorzec Stan zastąpił `if`/`switch` po stanie samochodu. Każdy stan sam wie, kiedy i do którego przejść.
- Dzięki rozdzieleniu logiki od interfejsu graficznego większość programu da się sprawdzić testami bez uruchamiania okna.

## Uruchomienie

Potrzebna jest Java 25 i Maven. W katalogu projektu:

```
mvn clean package
java -jar target/lab4-psp.jar
```

Symulacja rusza razem z oknem. Można też otworzyć projekt w IntelliJ IDEA jako projekt Maven i uruchomić klasę `Main`.
