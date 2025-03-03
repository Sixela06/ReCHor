package ch.epfl.rechor.journey;

import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

public class ParetoFront {
    public static ParetoFront EMPTY;
    private long[] paretoFrontTuples;

    private ParetoFront(long[] criterias) {
        paretoFrontTuples = criterias;
    }

    public int size(){
        return paretoFrontTuples.length;
    }

    public long get(int arrMins, int changes){

        for (long l : paretoFrontTuples) {
            if (PackedCriteria.arrMins(l) == arrMins && PackedCriteria.changes(l) == changes) {
                return l;
            }
        }
        throw new NoSuchElementException();
    }

    public void forEach(LongConsumer action){
        for (long l : paretoFrontTuples) {
            action.accept(l);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder().append("ParetoFront");

        for (long l : paretoFrontTuples) {
            if (PackedCriteria.hasDepMins(l)){
                sb.append(PackedCriteria.depMins(l)).append(" | ");
            }
            sb.append(PackedCriteria.arrMins(l)).append(" | ").append(PackedCriteria.changes(l)).append("\n");

        }
        return sb.toString();
    }



    public final class Builder {
        private long[] currentParetoFrontTuples;
        public Builder(){
            currentParetoFrontTuples = new long[0];
        }
        public Builder(Builder that){
            currentParetoFrontTuples = that.currentParetoFrontTuples.clone();
        }

        public boolean isEmpty(){
            return currentParetoFrontTuples.length == 0;
        }

        public Builder clear(){
            return new Builder();
        }

        public Builder add(long packedTuple){
            if (currentParetoFrontTuples.length == 0 ){
                currentParetoFrontTuples = new long[] {packedTuple};
            } else {
                int index = 0;
                while (tuplesComparison(currentParetoFrontTuples[index], packedTuple )){
                    index++;
                }

                //check if the new tuple dominates any other tuples in the latter part of the list

                for (int i = index; i < paretoFrontTuples.length; i++){

                }


            }

            return null;
        }

        /**
         *
         * @param tuple1
         * @param tuple2
         * @return true if tuple1 is inferior to tuple2 in the lexicographic order (depTime, arrTime, change)
         */
        private boolean tuplesComparison(long tuple1, long tuple2){
            return (PackedCriteria.depMins(tuple1) < PackedCriteria.depMins(tuple2) |
                    (PackedCriteria.depMins(tuple1) == PackedCriteria.depMins(tuple2) && PackedCriteria.arrMins(tuple1) < PackedCriteria.arrMins(tuple2)) |
                    (PackedCriteria.depMins(tuple1) == PackedCriteria.depMins(tuple2) && PackedCriteria.arrMins(tuple1) == PackedCriteria.arrMins(tuple2) && PackedCriteria.changes(tuple1) < PackedCriteria.changes(tuple2)) );
        }




    }
}
