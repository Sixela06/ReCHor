package ch.epfl.rechor.journey;

import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

public class ParetoFront {
    public static ParetoFront EMPTY;
    private long[] packedCriterias;

    private ParetoFront(long[] criterias) {
        packedCriterias = criterias;
    }

    public int size(){
        return packedCriterias.length;
    }

    public long get(int arrMins, int changes){

        for (long l : packedCriterias) {
            if (PackedCriteria.arrMins(l) == arrMins && PackedCriteria.changes(l) == changes) {
                return l;
            }
        }
        throw new NoSuchElementException();
    }

    public void forEach(LongConsumer action){
        for (long l : packedCriterias) {
            action.accept(l);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder().append("ParetoFront");

        for (long l : packedCriterias) {
            if (PackedCriteria.hasDepMins(l)){
                sb.append(PackedCriteria.depMins(l)).append(" | ");
            }
            sb.append(PackedCriteria.arrMins(l)).append(" | ").append(PackedCriteria.changes(l)).append("\n");

        }
        return sb.toString();
    }



    public final class Builder {
        private long[] tuples;
        public Builder(){
            tuples = new long[0];
        }
        public Builder(Builder that){
            tuples = that.tuples.clone();
        }

        public boolean isEmpty(){
            return tuples.length == 0;
        }

        public Builder clear(){
            return new Builder();
        }

//        public Builder add(long packedTuple){
//
//        }





    }
}
