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
         *
         * @param stationId
         * @return
         * @throws IndexOutOfBoundsException
         */
        public ParetoFront.Builder forStation(int stationId) throws IndexOutOfBoundsException{
            return stationFrontBuidlers[stationId];
        }

        public void setForStation(int stationId, ParetoFront.Builder builder) throws IndexOutOfBoundsException{
            stationFrontBuidlers[stationId] = builder;
        }

        public ParetoFront.Builder forTrip(int tripId){
            return tripFrontBuidlers[tripId];
        }

        public void setForTrip(int tripId, ParetoFront.Builder builder) throws IndexOutOfBoundsException{
            tripFrontBuidlers[tripId] = builder;
        }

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
