package ch.epfl.rechor.timetable;

import java.time.LocalDate;

public interface TimeTable extends Indexed {
    Stations stations();
    StationAliases stationAliases();
    Platforms platforms();
    Routes routes();
    Transfers transfers();
    Trips tripsFor(LocalDate date);
    Connections connectionsFor(LocalDate date);

    default boolean isStationId(int stopId){
        int a = 0;
        for (int i = 0; i< platforms().size();i++){
            if (stopId == platforms().stationId(i)){
                a += 1;
            }
        }
        return a == 0;
    }

    default boolean isPlatformId(int stopId){
        int a = 0;
        for (int i = 0; i< platforms().size();i++){
            if (stopId == platforms().stationId(i)){
                a += 1;
            }
        }
        return a >= 1;
    }

    default int stationId(int stopId){
        int a = 0;
        if(isStationId(stopId)){
            a = stopId;
        }else{
            for (int i = 0;i< platforms().size();i++){
                if (stopId == platforms().stationId(i)) {
                    a = i;
                }
            }
        }
        return a;
    }

    default String platformName(int stopId){
        String quai = null;
        if(isPlatformId(stopId)){
            quai = platformName(stopId);
        }
        return quai;
    }
}