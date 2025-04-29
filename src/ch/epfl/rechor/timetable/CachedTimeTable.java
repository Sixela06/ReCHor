package ch.epfl.rechor.timetable;

import java.time.LocalDate;

public class CachedTimeTable implements TimeTable{

    @Override
    public boolean isPlatformId(int stopId) {
        return underlyingTimetable.isPlatformId(stopId);
    }

    @Override
    public boolean isStationId(int stopId) {
        return underlyingTimetable.isStationId(stopId);
    }

    private final TimeTable underlyingTimetable;
    private Connections connections;
    private Trips trips;
    private LocalDate localDate;


    public CachedTimeTable(TimeTable timeTable){
        this.underlyingTimetable = timeTable;
    }

    @Override
    public Stations stations() {
        return underlyingTimetable.stations();
    }

    @Override
    public StationAliases stationAliases() {
        return underlyingTimetable.stationAliases();
    }

    @Override
    public Platforms platforms() {
        return underlyingTimetable.platforms();
    }

    @Override
    public Routes routes() {
        return underlyingTimetable.routes();
    }

    @Override
    public Transfers transfers() {
        return underlyingTimetable.transfers();
    }

    @Override
    public Trips tripsFor(LocalDate date) {
        if (localDate==null|!date.equals(localDate)){
            localDate = date;
            trips = underlyingTimetable.tripsFor(date);
        }
        return trips;

    }

    @Override
    public Connections connectionsFor(LocalDate date) {
        if (localDate==null | !date.equals(localDate)){
            localDate = date;
            connections = underlyingTimetable.connectionsFor(date);
        }
        return connections;

    }
}
