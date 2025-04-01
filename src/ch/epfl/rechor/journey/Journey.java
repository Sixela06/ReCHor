package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record Journey(List<Journey.Leg> legs) {
    public sealed interface Leg{


        public record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime){
            public IntermediateStop{
                Objects.requireNonNull(stop);
                Preconditions.checkArgument(!arrTime.isAfter(depTime));
            }
        }

        public record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime,
                                List<IntermediateStop> intermediateStops, Vehicle vehicle, String route, String destination)
        implements Leg{
            public Transport{
                intermediateStops = List.copyOf(intermediateStops);
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(depTime);
                Objects.requireNonNull(arrTime);
                Objects.requireNonNull(vehicle);
                Objects.requireNonNull(route);
                Objects.requireNonNull(destination);
                Preconditions.checkArgument(!arrTime.isBefore(depTime));
            }

        }

        public record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime) implements Leg {
            public Foot{
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(depTime);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(arrTime);
                Preconditions.checkArgument(!arrTime.isBefore(depTime));
            }
            public List<IntermediateStop> intermediateStops(){
                return List.of();
            };
            public boolean isTransfer(){
                return (depStop.name().equals(arrStop.name()));
            }


        }

        /**
         *
         * @return the departure stop of the leg
         */
        Stop depStop();

        /**
         *
         * @return the departure time of the leg
         */
        LocalDateTime depTime();

        /**
         *
         * @return the arrival stop of the leg
         */
        Stop arrStop();

        /**
         *
         * @return the arrival time of the leg
         */
        LocalDateTime arrTime();

        /**
         *
         * @return the list of all intermediate stops of the leg
         */
        List<IntermediateStop> intermediateStops();

        /**
         * Calculates the duration between the departure time and the arrival time of the leg
         * @return a {@code Duration}
         */
        default Duration duration(){
            return Duration.between(depTime(), arrTime());
        }


    }

    /**
     * Creates a journey
     *
     * @param legs - list of Leg composing the journey
     * @throws IllegalArgumentException if the legs in legs do not alternate between
     * leg.Foot and leg.Transport
     * @throws IllegalArgumentException if the departure time of the i-th leg preceeds the arrival time of the
     * i-1 -ith leg
     */
    public Journey(List<Journey.Leg> legs){
        this.legs = List.copyOf(legs);
        Preconditions.checkArgument(!legs.isEmpty());
        // les étapes à pied alternent avec celles en transport:
        for (int i = 0; i < legs.size()-1; ++i) {
            int a= 1;
            if (legs.get(i) instanceof Leg.Foot) {
                a= (-1)*a;
            }
            if (legs.get(i+1) instanceof Leg.Transport){
                a = (-1)*a;
            }
            Preconditions.checkArgument(a == 1);

        }

        for (int i = 0; i < legs.size()-1; ++i){
            Preconditions.checkArgument(!legs.get(i+1).depTime().isBefore(legs.get(i).arrTime()));
            Preconditions.checkArgument((legs.get(i).arrStop().name()).equals(legs.get(i+1).depStop().name()));

        }

    }

    /**
     *Gets the first stop of the journey
     * @return the first departure stop
     */
    public Stop depStop(){
        return legs.getFirst().depStop();
    }

    /**
     * Gets the last stop of the journey
     * @return the last arrival stop
     */
    public Stop arrStop(){
        return legs.getLast().arrStop();
    }

    /**
     * Gets the departure time of the journey
     * @return the departure time of the first leg
     */
    public LocalDateTime depTime(){
        return legs.getFirst().depTime();
    }

    /**
     * Gets the arrival time of the journey
      * @return the arrival time of the last leg
     */
    public LocalDateTime arrTime(){
        return legs.getLast().arrTime();
    }

    /**
     * Gets the duration of the journey
     * @return the duration of the journey
     */
    public Duration duration(){
        return Duration.between(depTime(), arrTime());
    }

}

