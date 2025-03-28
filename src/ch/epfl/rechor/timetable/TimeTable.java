package ch.epfl.rechor.timetable;

import java.time.LocalDate;

public interface TimeTable {
    Stations stations();
    StationAliases stationAliases();
    Platforms platforms();
    Routes routes();
    Transfers transfers();
    Trips tripsFor(LocalDate date);
    Connections connectionsFor(LocalDate date);

    default boolean isStationId(int stopId){
        return (0<=stopId && stopId < stations().size());
    }

    default boolean isPlatformId(int stopId){
        return !(0<=stopId && stopId < stations().size());
    }

    default int stationId(int stopId){
        int a = 0;
        if(isStationId(stopId)){
            a = stopId;
        }else{
            a = platforms().stationId(stopId-stations().size());
                }


        return a;
    }

    default String platformName(int stopId){
        String quai = null;
        if(isPlatformId(stopId)){
            quai = platforms().name(stopId - stations().size());
        }
        return quai;
    }
}