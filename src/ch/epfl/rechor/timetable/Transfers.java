package ch.epfl.rechor.timetable;

/**
 * This interface extends Indexed and interacts with the transfers in a list short[], those transfers are only between train stations and not platforms.
 */
public interface Transfers extends Indexed{
    /**
     *
     * @param id
     * @return
     */
    int depStationId(int id);
    int arrivingAt(int stationId);
    int minutesBetween(int depStationId, int arrStationId);
    int minutes(int id);
}
