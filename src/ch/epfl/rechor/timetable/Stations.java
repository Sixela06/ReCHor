package ch.epfl.rechor.timetable;

/**
 * This interface extends Indexed and interacts with the train stations data that are indexed in a list short[].
 */
public interface Stations extends Indexed{
    /**
     * this methode gives the name of a wanted train station.
     * @param id represent the postion (index) of the sought train name.
     * @return returns the train station name positioned at the given index id.
     */
    String name(int id);

    /**
     * this methode gives the longitude of a wanted train station.
     * @param id represent the postion (index) of the sought train longitude.
     * @return returns the longitude of the train station positioned at the given index id.
     */
    double longitude(int id);

    /**
     * this methode gives the latitude of a wanted train station.
     * @param id represent the postion (index) of the sought train latitude.
     * @return returns the latitude of the train station positioned at the given index id.
     */
    double latitude(int id);
}
