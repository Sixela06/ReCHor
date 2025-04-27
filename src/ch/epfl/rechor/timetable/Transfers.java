package ch.epfl.rechor.timetable;

/**
 * This interface extends Indexed and interacts with the transfers in a list short[], those transfers are only between train stations and not platforms.
 */
public interface Transfers extends Indexed {
    /**
     * this methode gives the index of the train station departure of a given transfer
     * @param id represents the index of a transfer
     * @return the index the train station departure of the given transfer.
     */
    int depStationId(int id);

    /**
     * this methode gives the packed range, following the PackedRange convention, of the indexes of the transfers that has as arrival a given train station.
     * @param stationId represents the index of a train station
     * @return returns a packed range of transfers
     */
    int arrivingAt(int stationId);

    /**
     * this methode tells how long a transfer between two train stations is (in minutes)
     * @param depStationId represents the departure train station index
     * @param arrStationId represents the arrival train station index.
     * @throws java.util.NoSuchElementException if the transfer does not exist.
     * @return returns the time of a transfer between the two train stations,
     */
    int minutesBetween(int depStationId, int arrStationId);

    /**
     * gives this methode gives in minutes the duration of a given transfer
     * @param id represents the index of a transfer
     * @return returns the duration, in minutes, of a transfer
     */
    int minutes(int id);
}
