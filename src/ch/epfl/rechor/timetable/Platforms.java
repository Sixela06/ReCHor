package ch.epfl.rechor.timetable;

/**
 * This interface extends Indexed and interacts with the train's platforms data name that are indexed in a list short[].
 */
public interface Platforms extends Indexed{
    /**
     * this methode gives the name of a wanted train's platform (ex. 70, A)
     * @param id represent the postion (index) of the sought train's platform name.
     * @return returns the train's platform name positioned at the given index id.
     */
    String name(int id);
    /**
     * this methode finds the departure stop id number of a given train platform..
     * @param id represent the postion (index) of the train platform (the train platform is the departure stop)
     * @return returns the departure stop id number.
     */
    int stationId(int id);
}
