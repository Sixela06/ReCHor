package ch.epfl.rechor.journey;

import javax.xml.datatype.Duration;
import java.time.LocalDateTime;
import java.util.List;

public record Journey(List<Journey.Leg> legs) {
    public interface Leg{


        public record IntermediateStop(){

        }

        public record Transport(){

        }

        public record Foot(){

        }
    }
    public Journey{
        if (legs.isEmpty()){
            throw new IllegalArgumentException();
        }
    }

    public Stop depStop(){
        return legs.getFirst().depStop;
    }
    public LocalDateTime depTime(){
        return legs.getFirst().depTime;
    }

    public LocalDateTime arrTime(){
        return legs.getLast().arrTime;
    }

    public Duration duration(){

    }

}

