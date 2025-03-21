package ch.epfl.rechor.journey;

import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

public class ParetoFront {
    public static ParetoFront EMPTY = new ParetoFront(new long[0]);
    private long[] paretoFrontTuples;

    private ParetoFront(long[] criterias) {
        paretoFrontTuples = criterias;
    }

    /**
     *
     * @return the size of the ParetoFront (the number of tuples it contains)
     */
    public int size(){
        return paretoFrontTuples.length;
    }

    /**
     *
     * @param arrMins
     * @param changes
     * @return the {@code long} packed criteria containing the specified departure and arrival times
     */
    public long get(int arrMins, int changes){

        for (long l : paretoFrontTuples) {
            if (PackedCriteria.arrMins(l) == arrMins && PackedCriteria.changes(l) == changes) {
                return l;
            }
        }
        throw new NoSuchElementException();
    }

    /**
     * All packed crtierias in accepts the {@code LongConsumer} action
      * @param action
     */
    public void forEach(LongConsumer action){
        for (long l : paretoFrontTuples) {
            action.accept(l);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder().append("ParetoFront").append("\n");

        for (long l : paretoFrontTuples) {
            if (PackedCriteria.hasDepMins(l)){
                sb.append(PackedCriteria.depMins(l)).append(" | ");
            }
            sb.append(PackedCriteria.arrMins(l)).append(" | ").append(PackedCriteria.changes(l)).append("\n");

        }
        return sb.toString();
    }


    /**
     * Builds a ParetoFront of packed criterias
     */
    public final static class Builder {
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
            currentParetoFrontTuples = new long[0];
            return this;
        }

        public Builder add(long packedTuple){
            if (isEmpty()){
                currentParetoFrontTuples = new long[] {packedTuple};
            } else {
                int insertionIndex = 0;

                while ( insertionIndex <= currentParetoFrontTuples.length-1 && (packedTuple & 0xFFFFFFFF00000000L) > currentParetoFrontTuples[insertionIndex]){

                    if (PackedCriteria.dominatesOrIsEqual(currentParetoFrontTuples[insertionIndex], packedTuple) && (packedTuple & 0xFFFFFFFF00000000L) != (currentParetoFrontTuples[insertionIndex] & 0xFFFFFFFF00000000L) ){
                        return this;
                        //will not add anything if the one being added is dominated by another one in the array.
                    }
                    insertionIndex++;
                }

                //check if the new tuple dominates any other tuples in the latter part of the list
                int dst = insertionIndex;
                for (int src = insertionIndex; src < currentParetoFrontTuples.length; src += 1) {
                    if (PackedCriteria.dominatesOrIsEqual(packedTuple, currentParetoFrontTuples[src]) ) continue;
                    if (dst != src) currentParetoFrontTuples[dst] = currentParetoFrontTuples[src];
                    dst += 1;
                }

                //create new array of lenght dst + 1 with the newly inserted value

                long[] newArray = new long[dst + 1];
                System.arraycopy(currentParetoFrontTuples, 0, newArray, 0, insertionIndex);
                newArray[insertionIndex] = packedTuple;
                System.arraycopy(currentParetoFrontTuples, insertionIndex, newArray, insertionIndex + 1, dst - insertionIndex);
                currentParetoFrontTuples = newArray.clone();

            }


            return this;
        }

        public Builder add(int arrMins, int changes, int payload){
            return add(PackedCriteria.pack(arrMins, changes, payload));
        }

        public Builder addAll(Builder that){
            that.forEach(value -> add(value));
            return this;
        }

        public ParetoFront build(){
            return new ParetoFront(currentParetoFrontTuples.clone());
        }


        public void forEach(LongConsumer action){
            for (long l : currentParetoFrontTuples) {
                action.accept(l);
            }
        }

        public boolean fullyDominates(Builder that, int depMins){
            for (long thatL: that.currentParetoFrontTuples){
                boolean temp = false;
                for (long l: currentParetoFrontTuples){
                    if (PackedCriteria.dominatesOrIsEqual(l, PackedCriteria.withDepMins(thatL, depMins))){
                        temp = true;
                        break;
                    }
                }
                if (!temp){
                    return false;
                }
            }
            return true;
        };


        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder().append("ParetoFrontBuilder").append("\n");

            for (long l : currentParetoFrontTuples) {
                if (PackedCriteria.hasDepMins(l)){
                    sb.append(PackedCriteria.depMins(l)).append(" | ");
                }
                sb.append(PackedCriteria.arrMins(l)).append(" | ").append(PackedCriteria.changes(l)).append("\n");

            }
            return sb.toString();
        }
    }
}
