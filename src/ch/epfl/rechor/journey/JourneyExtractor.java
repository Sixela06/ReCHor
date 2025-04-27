package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.TimeTable;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public abstract class JourneyExtractor {


    /**
     * Gets all the optimal journeys from a departure station for a given profile
     * @param profile the profile from which will be extracted the journeys
     * @param depStationId the departure station id
     * @return a List of {@code Journey} sorted by increasing departure times and then by increasing arrival times.
     */
    public static List<Journey> journeys(Profile profile, int depStationId){
        ParetoFront pf = profile.forStation(depStationId);

        List<Journey> journeys = new ArrayList<>();

        TimeTable timeTable = profile.timeTable();
        pf.forEach((long criteria) -> {
            List<Journey.Leg> journey = new ArrayList<>();
            long currentCriteria = criteria;
            int connectionId = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
            int arrStopId = 0;
            int arrStationId = 0;

            int firstConnectionDepStation = timeTable.stationId(profile.connections().depStopId(connectionId));
            if (depStationId != timeTable.stationId(firstConnectionDepStation)) {
                LocalDateTime initLegDepTime = profile.date().atStartOfDay().plusMinutes(PackedCriteria.depMins(criteria));
                journey.add(
                    new Journey.Leg.Foot(
                            buildStop(timeTable, depStationId),
                            initLegDepTime,
                            buildStop(timeTable ,profile.connections().depStopId(connectionId)),
                            initLegDepTime.plusMinutes(timeTable.transfers().minutesBetween(depStationId, firstConnectionDepStation))
                    )
                );
            }



            for (int i = 0; i < PackedCriteria.changes(criteria)+1; i++){


                connectionId = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
                LocalDateTime depTime = profile.date().atStartOfDay().plusMinutes(profile.connections().depMins(connectionId));
                int depStopId = profile.connections().depStopId(connectionId);
                int nextConnection = profile.connections().nextConnectionId(connectionId);
                int intermediateStops = Bits32_24_8.unpack8(PackedCriteria.payload(currentCriteria));
                List<Journey.Leg.IntermediateStop> intermediateStopsList = new ArrayList<>();
                arrStopId = profile.connections().arrStopId(connectionId);
                arrStationId = timeTable.stationId(arrStopId);

                for (int j = 0; j < intermediateStops; j++) {
                    intermediateStopsList.add(
                            new Journey.Leg.IntermediateStop(
                                    buildStop(timeTable, arrStopId),
                                    LocalDateTime.of(profile.date(), LocalTime.of(profile.connections().arrMins(connectionId)/60, profile.connections().arrMins(connectionId)%60 )),
                                    LocalDateTime.of(profile.date(), LocalTime.of(profile.connections().depMins(nextConnection)/60, profile.connections().depMins(nextConnection)%60 ))
                            )
                    );

                    connectionId = nextConnection;
                    nextConnection = profile.connections().nextConnectionId(connectionId);
                    arrStopId = profile.connections().arrStopId(connectionId);
                    arrStationId = timeTable.stationId(arrStopId);
                }

                LocalDateTime arrTime = profile.date().atStartOfDay().plusMinutes(profile.connections().arrMins(connectionId));

                journey.add(new Journey.Leg.Transport(buildStop(timeTable, depStopId), depTime, buildStop(timeTable, arrStopId) , arrTime, intermediateStopsList, timeTable.routes().vehicle( profile.trips().routeId(profile.connections().tripId(connectionId))), timeTable.routes().name( profile.trips().routeId(profile.connections().tripId(connectionId))) , profile.trips().destination(profile.connections().tripId(connectionId))));


                // get the next tuple
                if (PackedCriteria.changes(currentCriteria) > 0){
                    currentCriteria = profile.forStation(arrStationId).get(PackedCriteria.arrMins(criteria), PackedCriteria.changes(criteria)-i-1);
                }

                //add a foot step
                if (i != PackedCriteria.changes(criteria)) {

                    int packedConnection = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
                    int nextStopId = profile.connections().depStopId(packedConnection);
                    journey.add(new Journey.Leg.Foot(buildStop(timeTable, arrStopId), arrTime, buildStop(timeTable, nextStopId), arrTime.plusMinutes(timeTable.transfers().minutesBetween(arrStationId, timeTable.stationId(nextStopId)))));
                }


            }

            if (arrStationId != profile.arrStationId()){
                LocalDateTime lastLegDepTime = journey.getLast().arrTime();
                journey.add(
                        new Journey.Leg.Foot(
                                buildStop(timeTable, arrStopId),
                                lastLegDepTime,
                                buildStop(timeTable, profile.arrStationId()),
                                lastLegDepTime.plusMinutes(timeTable.transfers().minutesBetween(arrStationId, timeTable.stationId(arrStationId)))
                        )
                );
            }
            journeys.add(new Journey(journey));
        });

        journeys.sort(Comparator
                .comparing(Journey::depTime)
                .thenComparing(Journey::arrTime));

        return journeys;
    }

    /**
     * Builds a Stop using the stopId provided in the timetable
     * @param timeTable the timetable used to reference the stop information
     * @param stopId the id of the stop
     * @return a Stop corresponding to the stopId
     */
    private static Stop buildStop(TimeTable timeTable, int stopId){
        int stationId = timeTable.stationId(stopId);
        return new Stop(timeTable.stations().name(stationId), timeTable.platformName(stopId), timeTable.stations().longitude(stationId), timeTable.stations().latitude(stationId));
    }
}
