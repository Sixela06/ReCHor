package ch.epfl.rechor.timetable;


import ch.epfl.rechor.journey.Vehicle;

/**
 * This interface extends Indexed and interacts with the transport lines  data  that are indexed in a list short[].
 */
public interface Routes extends Indexed {
    /**
     * this methode gives the type of that transportation that runs on a given transport line.
     * @param id represent the postion (index) of the sought transport line.
     * @return returns the type od transportation.
     */
    Vehicle vehicle(int id);
    /**
     * this methode gives the name of a given transport line.
     * @param id represent the postion (index) of the sought transport line.
     * @return returns the name of the transport line..
     */
    String name(int id);
}
