package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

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

    public Journey(List<Journey.Leg> legs) {
        this.legs = List.copyOf(legs); // copie defensive (je pense ca doit marcher comme ca)
//        if (legs.isEmpty()){
//            throw new IllegalArgumentException();
//        }
        Preconditions.checkArgument(!legs.isEmpty()); //faut utiliser preconditions (mais ca fait la meme chose)
        for (int i = 0; i < legs.size()-1; ++i) {
            if (legs.get(i) instanceof Leg.Foot() && legs.get(i+1) instanceof Leg.Foot()) {
                //un truc du genre je sais meme pas si le if est bon
            }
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

