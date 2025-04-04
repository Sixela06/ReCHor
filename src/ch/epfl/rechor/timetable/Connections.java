package ch.epfl.rechor.timetable;


/**
 * This interface extends Indexed and interacts with the connections in a list short[] (the connections are ordered in a decreasing wasy following the departure time).
 */
public interface Connections extends Indexed {
    /** this methode gives the index of the departure stop of the connection.
     * @param id represents the index of the connection.
     * @return returns the departure stop
     */
    int depStopId(int id);

    /**
     * this methode gives the departure time of a given connection.
     * @param id represents the index of a connection
     * @return returns a departure time in minutes.
     */
    int depMins(int id);

    /** this methode gives the index of the arrival stop of the connection.
     * @param id represents the index of the connection.
     * @return returns the arrival stop
     */
    int arrStopId(int id);
    /**
     * this methode gives the arrival time of a given connection.
     * @param id represents the index of a connection
     * @return returns a arrival time in minutes.
     */
    int arrMins(int id);

    /**
     * this methode gives the index of the trip in which teh connection is in
     * @param id represents the index of a connection
     * @return returns the index of a trip
     */
    int tripId(int id);

    /**
     * this methode gives the position of the connection in the trip it is in
     * @param id represents the index of a connection
     * @return the position of the connection in a trip.
     */
    int tripPos(int id);

    /**
     * this methode gives the index of the next connection of the trip in which the given connection is in (returns the first position of the trip if the connection is the the last pos)
     * @param id represents the index of a connection
     * @return returns the index of the next connection
     */
    int nextConnectionId(int id);
}
