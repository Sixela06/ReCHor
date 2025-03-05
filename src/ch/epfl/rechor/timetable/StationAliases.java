package ch.epfl.rechor.timetable;

/**
 * This interface extends Indexed and interacts with the train stations data name that are indexed in a list short[].
 */
public interface StationAliases extends Indexed{
    /**
     * this methode gives the alias of a wanted train station.
     * @param id represent the postion (index) of the sought train alias.
     * @return returns the train station alias positioned at the given index id.
     */
    String alias(int id);
    /**
     * this methode gives the name of a wanted train station.
     * @param id represent the postion (index) of the sought train name.
     * @return returns the train station name positioned at the given index id.
     */
    String stationName(int id);

}
