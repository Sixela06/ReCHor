package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.TimeTable;

import javax.rmi.ssl.SslRMIClientSocketFactory;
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

            int arrMins = PackedCriteria.arrMins(criteria);
            int changes = PackedCriteria.changes(criteria);

            long currentCriteria = criteria;
            int connectionId = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
            int firstConnectionDepStation = timeTable.stationId(profile.connections().depStopId(connectionId));
            if (depStationId != timeTable.stationId(firstConnectionDepStation)) {
                LocalDateTime initLegDepTime = profile.date().atStartOfDay().plusMinutes(PackedCriteria.depMins(criteria));
                journey.add(
                    new Journey.Leg.Foot(
                            new Stop(timeTable.stations().name(depStationId), null, timeTable.stations().longitude(depStationId), timeTable.stations().longitude(depStationId)),
                            initLegDepTime,
                            new Stop(timeTable.stations().name(firstConnectionDepStation), timeTable.platformName(profile.connections().depStopId(connectionId)), timeTable.stations().longitude(firstConnectionDepStation), timeTable.stations().longitude(firstConnectionDepStation)),
                            initLegDepTime.plusMinutes(timeTable.transfers().minutesBetween(depStationId, firstConnectionDepStation))
                    )
                );
            }

            int arrStopId = 0;
            int arrStationId = 0;

            for (int i = 0; i < PackedCriteria.changes(criteria)+1; i++){



                String depStationName = timeTable.stations().name(depStationId);

                connectionId = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
                int depMins = PackedCriteria.depMins(currentCriteria);
                LocalDateTime depTime = profile.date().atStartOfDay().plusMinutes(profile.connections().depMins(connectionId));
                int depStopId = profile.connections().depStopId(connectionId);
                int depStationId_c = timeTable.stationId(depStopId);
                String depStationName_c = timeTable.stations().name(depStationId_c);



                int nextConnection = profile.connections().nextConnectionId(connectionId);

                int intermediateStops = Bits32_24_8.unpack8(PackedCriteria.payload(currentCriteria));

                List<Journey.Leg.IntermediateStop> intermediateStopsList = new ArrayList<>();
                arrStopId = profile.connections().arrStopId(connectionId);
                arrStationId = timeTable.stationId(arrStopId);
                int depStationId2 = timeTable.stationId(depStopId);

                Stop depStop = new Stop(timeTable.stations().name(depStationId2), timeTable.platformName(depStopId), timeTable.stations().longitude(depStationId2), timeTable.stations().latitude(depStationId2));


                for (int j = 0; j < intermediateStops; j++) {

                    intermediateStopsList.add(
                            new Journey.Leg.IntermediateStop(
                                    new Stop(timeTable.stations().name(arrStationId), timeTable.platformName(arrStopId), timeTable.stations().longitude(arrStationId), timeTable.stations().latitude(arrStationId)),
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

                Stop arrStop = new Stop(timeTable.stations().name(arrStationId), timeTable.platformName(arrStopId), timeTable.stations().longitude(arrStationId), timeTable.stations().latitude(arrStationId));


                journey.add(new Journey.Leg.Transport(depStop, depTime, arrStop, arrTime, intermediateStopsList, timeTable.routes().vehicle( profile.trips().routeId(profile.connections().tripId(connectionId))), timeTable.routes().name( profile.trips().routeId(profile.connections().tripId(connectionId))) , profile.trips().destination(profile.connections().tripId(connectionId))));
                // get the next tuple
                if (PackedCriteria.changes(currentCriteria) > 0){
                    currentCriteria = profile.forStation(arrStationId).get(PackedCriteria.arrMins(criteria), PackedCriteria.changes(criteria)-i-1);
                }

                //add a foot step
                if (i != PackedCriteria.changes(criteria)) {

                    int packedConnection = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
                    int nextStopId = profile.connections().depStopId(packedConnection);
                    Stop nextStop = new Stop(timeTable.stations().name(timeTable.stationId(nextStopId)), timeTable.platformName(nextStopId), timeTable.stations().longitude(timeTable.stationId(nextStopId)), timeTable.stations().latitude(timeTable.stationId(nextStopId)));

                    journey.add(new Journey.Leg.Foot(arrStop, arrTime, nextStop, arrTime.plusMinutes(timeTable.transfers().minutesBetween(arrStationId, timeTable.stationId(nextStopId)))));
                }


            }

            if (arrStationId != profile.arrStationId()){
                LocalDateTime lastLegDepTime = journey.getLast().arrTime();
                journey.add(
                        new Journey.Leg.Foot(
                                new Stop(timeTable.stations().name(arrStationId), timeTable.platformName(arrStopId), timeTable.stations().longitude(arrStationId), timeTable.stations().latitude(arrStationId)),
                                lastLegDepTime,
                                new Stop(timeTable.stations().name(profile.arrStationId()), null, timeTable.stations().longitude(profile.arrStationId()), timeTable.stations().latitude(profile.arrStationId())),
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
}
