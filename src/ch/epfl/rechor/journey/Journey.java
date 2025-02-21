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
        // elle n'est pas vide:
        Preconditions.checkArgument(!legs.isEmpty());//faut utiliser preconditions (mais ca fait la meme chose)

        // les étapes à pied alternent avec celles en transport:
        for (int i = 0; i < legs.size()-1; ++i) {
            int a= 1;
            if (legs.get(i) instanceof Leg.Foot) {
                a= (-1)*a;
                //un truc du genre je sais meme pas si le if est bon
            }
            if (legs.get(i+1) instanceof Leg.Transport){
                a = (-1)*a;
            }
            Preconditions.checkArgument(a == 1);

        }

        //l'instant de départ ne précède pas celui d'arrivée de la précédente;
        for (int i = 0; i < legs.size()-1; ++i){
            Preconditions.checkArgument(!legs.get(i+1).depTime().isBefore(legs.get(i).arrTime()));
            Preconditions.checkArgument((legs.get(i).arrStop().name()).equals(legs.get(i+1).depStop().name()));

        }

//        //l'arrêt de départ est identique à l'arrêt d'arrivée de la précédente:
//        for (int i = 0; i < legs.size()-1; ++i){
//            Preconditions.checkArgument((legs.get(i).arrStop().name()).equals(legs.get(i+1).depStop().name()));
//        }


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

