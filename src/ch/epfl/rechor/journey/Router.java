package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;

import java.time.LocalDate;
import java.util.NoSuchElementException;

/**
 * Router is an object capable of calculating all profiles for a given timetable.
 * @param timeTable a timetable from which will the calculated the profiles
 */
public record Router(TimeTable timeTable) {

    /**
     * Calculates a profile of all optimal journeys at a given date to arrive at a given destination station
     * using the CSA algorithm.
     * @param date the date of the profile
     * @param destStationId the destination station id
     * @return a profile of the optimal journeys going to the given destination
     */
    public Profile profile(LocalDate date, int destStationId){

        int[] walkingTimes = new int[timeTable.stations().size()];
        for (int i = 0; i < timeTable.stations().size(); i++) {
            try {
                walkingTimes[i] = timeTable.transfers().minutesBetween(i, destStationId);
            }
            catch (NoSuchElementException e) {
                walkingTimes[i] = -1;
            }
        }

        Profile.Builder profileBuilder = new Profile.Builder(timeTable, date, destStationId);
        Connections connections = timeTable.connectionsFor(date);
        for (int currentConnection = 0;  currentConnection < connections.size();  currentConnection++) {
            ParetoFront.Builder pf = new ParetoFront.Builder();
            int connectionDepStopId = connections.depStopId(currentConnection);
            int connectionDepStationId = timeTable.stationId(connectionDepStopId);
            int connectionArrStopId = connections.arrStopId(currentConnection);
            int connectionArrStationId = timeTable.stationId(connectionArrStopId);
            int connectionDepTime = connections.depMins(currentConnection);
            int connectionArrTime = connections.arrMins(currentConnection);

            //System.out.println(connectionDepTime);

            //Marcher
            if (walkingTimes[connectionArrStationId] != -1) {
                pf.add(PackedCriteria.pack(connectionArrTime+walkingTimes[connectionArrStationId], 0, currentConnection));
            }

            //Continuer
            if (profileBuilder.forTrip(connections.tripId(currentConnection)) != null){
                pf.addAll(profileBuilder.forTrip(connections.tripId(currentConnection)));
            }


            //Changer
            if (profileBuilder.forStation(connectionArrStationId) != null){
                int finalCurrentConnection = currentConnection;
                profileBuilder.forStation(connectionArrStationId).forEach(tuple -> {
                    if (PackedCriteria.depMins(tuple) >= connectionArrTime) {
                        pf.add(PackedCriteria.pack(PackedCriteria.arrMins(tuple), PackedCriteria.changes(tuple)+1, finalCurrentConnection));
                    }
                });
            }


            //Update the profile
            if (!pf.build().equals(ParetoFront.EMPTY)){
                int tripId = connections.tripId(currentConnection);
                profileBuilder.setForTrip(tripId, pf);

                if (profileBuilder.forStation(connectionDepStationId) == null || !profileBuilder.forStation(connectionDepStationId).fullyDominates(pf, connectionDepTime)){
                    int packedTransferInterval = timeTable.transfers().arrivingAt(connectionDepStationId);
                    for (int transferId = PackedRange.startInclusive(packedTransferInterval); transferId<PackedRange.endExclusive(packedTransferInterval); transferId++){
                        int depTime = connectionDepTime - timeTable.transfers().minutes(transferId);
                        int depStationId = timeTable.transfers().depStationId(transferId);
                        int finalCurrentConnection1 = currentConnection;
                        pf.forEach(tuple -> {
                            int tupleArrTime = PackedCriteria.arrMins(tuple);
                            int tupleChanges = PackedCriteria.changes(tuple);
                            int payload = Bits32_24_8.pack(finalCurrentConnection1, Math.abs(connections.tripPos(finalCurrentConnection1)-connections.tripPos(PackedCriteria.payload(tuple))));

                            profileBuilder.setForStation(depStationId ,
                                    (profileBuilder.forStation(depStationId) == null ? new ParetoFront.Builder() : profileBuilder.forStation(depStationId)).add(PackedCriteria.withDepMins(PackedCriteria.pack(tupleArrTime, tupleChanges, payload), depTime )));
                        });
                }



                }


            }

        }

        return profileBuilder.build();
    }
}
