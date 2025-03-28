package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.TimeTable;

import javax.rmi.ssl.SslRMIClientSocketFactory;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public abstract class JourneyExtractor {
    public static List<Journey> journeys(Profile profile, int depStationId){
        ParetoFront pf = profile.forStation(depStationId);

        List<Journey.Leg> journey = new ArrayList<>();
        List<Journey> journeys = new ArrayList<>();

        TimeTable timeTable = profile.timeTable();
        pf.forEach((long criteria) -> {

            int depMins = PackedCriteria.depMins(criteria);
            LocalDateTime depTime = LocalDateTime.of(profile.date(), LocalTime.of(depMins/60, depMins%60));
            int arrMins = PackedCriteria.arrMins(criteria);
            int changes = PackedCriteria.changes(criteria);


            long currentCriteria = criteria;
            for (int i = 0; i < PackedCriteria.changes(currentCriteria); i++){



                int connectionId = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
                int intermediateStops = Bits32_24_8.unpack8(PackedCriteria.payload(currentCriteria));

                List<Journey.Leg.IntermediateStop> intermediateStopsList = new ArrayList<>();
                int arrStopId = profile.connections().arrStopId(connectionId);
                int arrStationId = timeTable.stationId(arrStopId);
                int nextConnection = profile.connections().nextConnectionId(connectionId);
                int depStopId = profile.connections().depStopId(arrStopId);
                int depStationId2 = timeTable.stationId(depStopId);

                for (int j = 0; j < intermediateStops; j++) {
                    Stop s =                                     new Stop(timeTable.stations().name(arrStationId), timeTable.platformName(arrStopId), timeTable.stations().longitude(arrStationId), timeTable.stations().latitude(arrStationId));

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

                LocalDateTime arrTime = LocalDateTime.of(profile.date(), LocalTime.of(profile.connections().arrMins(connectionId)/60, profile.connections().arrMins(connectionId)%60 ));

                Stop depStop = new Stop(timeTable.stations().name(depStationId2), timeTable.platformName(depStopId), timeTable.stations().longitude(depStationId2), timeTable.stations().latitude(depStationId2));
                Stop arrStop = new Stop(timeTable.stations().name(arrStationId), timeTable.platformName(arrStopId), timeTable.stations().longitude(arrStationId), timeTable.stations().latitude(arrStationId));

                journey.add(new Journey.Leg.Transport(depStop, depTime, arrStop, arrTime, intermediateStopsList, timeTable.routes().vehicle( profile.trips().routeId(profile.connections().tripId(connectionId))), timeTable.routes().name( profile.trips().routeId(profile.connections().tripId(connectionId))) , profile.trips().destination(profile.connections().tripId(connectionId))));
                // get the next tuple

                System.out.println(arrMins + " / " + (changes-i-1));
                System.out.println(profile.forStation(arrStationId));


                currentCriteria = profile.forStation(arrStationId).get(PackedCriteria.arrMins(criteria), PackedCriteria.changes(currentCriteria)-1);

                //add a foot step
                if (PackedCriteria.changes(currentCriteria) > 0) {

                    int packedConnection = Bits32_24_8.unpack24(PackedCriteria.payload(currentCriteria));
                    int nextStopId = profile.connections().depStopId(packedConnection);
                    Stop nextStop = new Stop(timeTable.stations().name(nextStopId), timeTable.platforms().name(nextStopId), timeTable.stations().longitude(nextStopId), timeTable.stations().latitude(nextStopId));

                    journey.add(new Journey.Leg.Foot(arrStop, arrTime, nextStop, LocalDateTime.of(profile.date(), LocalTime.of(profile.connections().depMins(packedConnection)/60, profile.connections().depMins(packedConnection)%60))) );

                }


            }

            journeys.add(new Journey(journey));

        });



        return journeys;
    }
}
