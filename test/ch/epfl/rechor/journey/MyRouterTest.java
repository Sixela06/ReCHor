package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;


public class MyRouterTest {

    private static int stationId(TimeTable timeTable, String name) {
        var stations = timeTable.stations();
        for (var i = 0; i < stations.size(); i += 1)
            if (stations.name(i).equals(name)) return i;
        throw new NoSuchElementException();
    }


    @Test
    void routerTest1() throws IOException {

        TimeTable timeTable = FileTimeTable.in(Path.of("timetable"));

        Router router = new Router(timeTable);
        Profile p = router.profile(LocalDate.of(2025, Month.MAY, 28), stationId(timeTable, "Gruy" +
                "ères"));
        System.out.println(p.forStation(stationId(timeTable, "Ecublens VD, EPFL")));

        //JourneyExtractor.journeys(p, stationId(timeTable.stations(), "Ecublens VD, EPFL") );


    }

    public static void main(String[] args) throws IOException {
        routertest2();
    }


    static void routertest2() throws IOException {
        long tStart = System.nanoTime();

        TimeTable timeTable =
                new CachedTimeTable(FileTimeTable.in(Path.of("timetable")));
        Stations stations = timeTable.stations();
        LocalDate date = LocalDate.of(2025, Month.MAY, 28);
        int depStationId = stationId(timeTable, "Ecublens VD, EPFL");
        int arrStationId = stationId(timeTable, "Gruyères");
        Router router = new Router(timeTable);
        Profile profile = router.profile(date, arrStationId);
        Journey journey = JourneyExtractor
                .journeys(profile, depStationId)
                .get(32);
        System.out.println(JourneyIcalConverter.toIcalendar(journey));

        double elapsed = (System.nanoTime() - tStart) * 1e-9;
        System.out.printf("Temps écoulé : %.3f s%n", elapsed);
    }


    static void routertest3() throws IOException {
        TimeTable timeTable =
                new CachedTimeTable(FileTimeTable.in(Path.of("timetable")));


        Stations stations = timeTable.stations();
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        int depStationId = stationId(timeTable, "Ecublens VD, EPFL");
        int arrStationId = stationId(timeTable, "Gruyères");

        Profile p1 = new Router(timeTable).profile(date, arrStationId);
        Profile p2 = readProfile();
        List<Journey> j1 = JourneyExtractor.journeys(p1, depStationId);
        List<Journey> j2 = JourneyExtractor.journeys(p2, depStationId);

        System.out.println(new HashSet<>(j1).equals(new HashSet<>(j2)));

        for (int i = 0; i < Math.min(j1.size(), j2.size()); i++) {
            if (!j1.get(i).equals(j2.get(i))) {
                System.out.println("----------------------------------------------------------------");
                System.out.println(i);
                System.out.println(JourneyIcalConverter.toIcalendar(j1.get(i)));
                System.out.println(JourneyIcalConverter.toIcalendar(j2.get(i)));
            }
        }
    }


    private static Profile readProfile() throws IOException {
        var timeTable = FileTimeTable.in(Path.of("timetable"));
        var date = LocalDate.of(2025, Month.MARCH, 18);
        var arrStationId = stationId(timeTable, "Gruyères");

        var path = Path.of("profile_" + date + "_" + arrStationId + ".txt");
        try (BufferedReader r = Files.newBufferedReader(path)) {
            var profileB = new Profile.Builder(timeTable, date, arrStationId);
            var stationId = -1;
            var line = (String) null;
            while ((line = r.readLine()) != null) {
                stationId += 1;
                if (line.isEmpty()) continue;
                var frontB = new ParetoFront.Builder();
                for (var t : line.split(","))
                    frontB.add(Long.parseLong(t, 16));
                profileB.setForStation(stationId, frontB);
            }
            return profileB.build();
        }
    }

}
