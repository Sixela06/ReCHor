package ch.epfl.rechor.timetable;

import java.time.LocalDate;
/**
 * This interface represents a timetable of the public transports.
 */
public interface TimeTable {
    /**
     * this methode gives the indexes of all train stations in the timetable.
     * @return returns a list of indexes
     */
    Stations stations();

    /**
     * this methode gives of all aliases indexed in the timetable.
     * @return returns a list of aliases
     */
    StationAliases stationAliases();

    /**
     * this methode gives of all platforms indexed in the timetable
     * @return returns a list of platforms
     */
    Platforms platforms();

    /**
     * this methode gives all routes indexed in timetable
     * @return returns a list of routes
     */
    Routes routes();

    /**
     * this methode gives all tranfers indexed in timetable
     * @return returns a list of transfers
     */
    Transfers transfers();

    /**
     * this methode gives all trips indexed in timetable for a given day.
     * @param date represents a day (date)
     * @return returns a list of trips
     */
    Trips tripsFor(LocalDate date);

    /**
     * this methode gives all connections indexed in timetable for a given day
     * @param date represents a day (date)
     * @return returns a list of connections
     */
    Connections connectionsFor(LocalDate date);

    /**
     * this methode returns true only of the given index represents a station and not a platforms as well
     * @param stopId represents the index of the stop
     * @return returns false if the given stop id represents a platform as well as a station
     */
    default boolean isStationId(int stopId){
        return (0<=stopId && stopId < stations().size());
    }

    /**
     * this methode returns true only of the given index represents not only a station but a platforms as well
     * @param stopId represents the index of the stop
     * @return returns false if the given stop id represents only a station
     */
    default boolean isPlatformId(int stopId){
        return !(0<=stopId && stopId < stations().size());
    }

    /**
     * this methode gives the index of the station of a given stop id (is identical to the stopID if its a station)
     * @param stopId represents the index of the stop
     * @return the index of the station
     */
    default int stationId(int stopId){
        int a = 0;
        if(isStationId(stopId)){
            a = stopId;
        }else{
            a = platforms().stationId(stopId-stations().size());
                }


        return a;
    }

    /**
     * this methode gives the name of the platform of the given stop id, unless its a station in which case null is returned.
     * @param stopId represents the index of the stop
     * @return retunrs the name of the platforms of the given stop id.
     */
    default String platformName(int stopId){
        String quai = null;
        if(isPlatformId(stopId)){
            quai = platforms().name(stopId - stations().size());
        }
        return quai;
    }
}