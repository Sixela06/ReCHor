package ch.epfl.rechor.timetable;

/**
 * This Interface will be extended by every other interface of the package "timetable".
 * It will manage schedule data which is contained in a list (type short[]).
 */
public interface Indexed {
    /**
     *
     * @return returns the size / number of element of a given list (type short[]) the list representing schedule data.
     */
    int size();
}
