package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.*;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public record FileTimeTable(Path directory, List<String> stringTable, Stations stations, StationAliases stationAliases, Platforms platforms, Routes routes, Transfers transfers) implements TimeTable {

    public static TimeTable in(Path directory) throws IOException {
        return null;
    }

    @Override
    public Trips tripsFor(LocalDate date) {
        return null;
    }

    @Override
    public Connections connectionsFor(LocalDate date) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }
}
