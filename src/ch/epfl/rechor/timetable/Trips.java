package ch.epfl.rechor.timetable;
/**
 * This interface extends Indexed and interacts with the trips in a list short[],
 */
public interface Trips extends Indexed{
    /**
     * this methode gives the route id in which a given trip is in.
     * @param id represent the trip
     * @return returns the route index of the trip.
     */
    int routeId(int id);

    /**
     * this methode gives the final destination of a given trip.
     * @param id represents the index of a trip.
     * @return returns the name, in string, of a trip
     */
    String destination(int id);
}
