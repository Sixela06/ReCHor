package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * a Profile contains all the ParetoFont to go to its specified arrival station from all the stations at a given day.
 * @param timeTable
 * @param date
 * @param arrStationId
 * @param stationFront
 */
public record Profile(TimeTable timeTable, LocalDate date, int arrStationId, List<ParetoFront>  stationFront) {
    public Profile(TimeTable timeTable, LocalDate date, int arrStationId, List<ParetoFront> stationFront){
        this.stationFront = List.copyOf(stationFront);
        this.timeTable = timeTable;
        this.date = date;
        this.arrStationId = arrStationId;
    }

    /**
     *
     * @return all the connections for the date of the profile
     */
    public Connections connections() {
        return timeTable.connectionsFor(date);
    }

    /**
     *
     * @return all the trips for the date of the profile
     */
    public Trips trips() {
        return timeTable.tripsFor(date);
    }

    /**
     * Gets the ParetoFront corresponding to the station
     * @param stationId the id of the station
     * @throws IndexOutOfBoundsException if the index is invalid
     * @return the Pareto Front corresponding to the stationId
     */
    public ParetoFront forStation(int stationId){
        return stationFront.get(stationId);
    }

    /**
     * Builds a Profile
     */
    public final static class Builder{
        private ParetoFront.Builder[] stationFrontBuidlers;
        private ParetoFront.Builder[] tripFrontBuidlers;
        private final TimeTable timeTable;
        private final LocalDate date;
        private final int arrStationId;
        public Builder(TimeTable timeTable, LocalDate date, int arrStationId){
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;
            stationFrontBuidlers = new ParetoFront.Builder[timeTable.stations().size()];
            tripFrontBuidlers = new ParetoFront.Builder[timeTable.tripsFor(date).size()];
        }

        /**
         * Gets the ParetoFront Builder associated to the specified station.
         * The ParetoFront Builder is the builder of the ParetoFront of all journeys going from the specified station
         * to the arrival station of the profile.
         * @param stationId the id of the station
         * @return the ParetoFront Builder of the station. null if setForStation has never been called for the stationId
         * @throws IndexOutOfBoundsException
         */
        public ParetoFront.Builder forStation(int stationId) throws IndexOutOfBoundsException{
            return stationFrontBuidlers[stationId];
        }

        /**
         * Sets a ParetoFront Builder to the specified station
         * @param stationId the id of the station
         * @param builder the ParetoFront Builder to add
         * @throws IndexOutOfBoundsException if the stationId does not exist
         */
        public void setForStation(int stationId, ParetoFront.Builder builder) throws IndexOutOfBoundsException{
            stationFrontBuidlers[stationId] = builder;
        }

        /**
         * returns the ParetoFront Builder of associated to the specified trip
         * The ParetoFront Builder is the builder of the ParetoFront starting from the trip to the profile arrival station
         *
         * @param tripId the id of the trip
         * @return the ParetoFront Builder associated to the trip. Null if setForTrip has never been called for the tripId.
         */
        public ParetoFront.Builder forTrip(int tripId){
            return tripFrontBuidlers[tripId];
        }

        /**
         * Sets a ParetoFront Builder to the specified trip
         * @param tripId the id of the trip
         * @param builder the builder to be added
         * @throws IndexOutOfBoundsException if the tripId is invalid
         */
        public void setForTrip(int tripId, ParetoFront.Builder builder) throws IndexOutOfBoundsException{
            tripFrontBuidlers[tripId] = builder;
        }

        /**
         * Builds the profile with the builder's ParetoFront corresponding to all the stations
         * @return a simple profile
         */
        public Profile build(){
            List<ParetoFront> stationFronts = new ArrayList<>();
            for (ParetoFront.Builder builder : stationFrontBuidlers) {
                if (builder == null){
                    stationFronts.add(ParetoFront.EMPTY);
                } else {
                    stationFronts.add(builder.build());
                }
            }
            return new Profile(timeTable, date, arrStationId, stationFronts);
        }



    }
}
