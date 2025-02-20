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
                Preconditions.checkArgument(!arrTime.isBefore(depTime));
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
                return (depStop.equals(arrStop));
            }


        }

        Stop depStop();
        LocalDateTime depTime();
        Stop arrStop();
        LocalDateTime arrTime();
        List<IntermediateStop> intermediateStops();
        default Duration duration(){
            return Duration.between(depTime(), arrTime());
        }


    }

    public Journey {
        legs = List.copyOf(legs); // copie defensive (je pense ca doit marcher comme ca)
//        if (legs.isEmpty()){
//            throw new IllegalArgumentException();
//        }
        Preconditions.checkArgument(!legs.isEmpty()); //faut utiliser preconditions (mais ca fait la meme chose)
        for (int i = 0; i < legs.size()-1; ++i) {
            if (legs.get(i) instanceof Leg.Foot) {
                //un truc du genre je sais meme pas si le if est bon
            }
        }

    }

    public Stop depStop(){
        return legs.getFirst().depStop();
    }
    public Stop arrStop(){
        return legs.getLast().arrStop();
    }
    public LocalDateTime depTime(){
        return legs.getFirst().depTime();
    }

    public LocalDateTime arrTime(){
        return legs.getLast().arrTime();
    }

    public Duration duration(){
        return Duration.between(depTime(), arrTime());
    }

}

