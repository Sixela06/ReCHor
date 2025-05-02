package ch.epfl.rechor.journey;

import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

public class ParetoFront {
    public static ParetoFront EMPTY = new ParetoFront(new long[0]);
    private long[] paretoFrontTuples;

    /**
     * Creates a paretoFront with the list of tuples given
     * @param criterias a list of criteria
     */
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
     * @param arrMins the arrival time of the desired tuple
     * @param changes the number of changes of the desired tuple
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
     * All tuples in the ParetoFront accepts the {@code LongConsumer} action
      * @param action the {@code LongConsumer} action to be accetped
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
            sb.append(PackedCriteria.arrMins(l)).append(" | ").append(PackedCriteria.changes(l)).append(" | ").append(PackedCriteria.payload(l)).append("\n");

        }
        return sb.toString();
    }


    /**
     * Builds a ParetoFront of packed criterias
     */
    public final static class Builder {
        private static final int INITIAL_CAPACITY = 2;
        private long[] currentParetoFrontTuples;
        private int capacity;
        private int effectiveCapacity;

        /**
         * Initialises a ParetoFront Builder
         */
        public Builder(){
            capacity = INITIAL_CAPACITY;
            currentParetoFrontTuples = new long[capacity];
        }

        /**
         * Copies the builder in argument
         * @param that the builder to be copied
         */
        public Builder(Builder that){
            effectiveCapacity = that.effectiveCapacity;
            capacity = that.capacity;
            currentParetoFrontTuples = that.currentParetoFrontTuples.clone();
        }

        /**
         * Checks if the builder is empty (contains no tuples)
         * @return {@code true} is the builder is empty. {@code false} otherwise.
         */
        public boolean isEmpty(){
            for (long l : currentParetoFrontTuples) {
                if (l != 0) return false;
            };
            return true;
        }

        /**
         * Clears the builder
         * @return the builder for method chaining
         */
        public Builder clear(){
            capacity = INITIAL_CAPACITY;
            currentParetoFrontTuples = new long[capacity];
            effectiveCapacity = 0;
            return new Builder();
        }

        /**
         * Adds a packed tuple to the ParetoFront in construction.
         * A tuple will only be added to the ParetoFront in construction if it is not dominated by any other tuple currently in the ParetoFront.
         * If the newly added tuple dominates any other tuple already present, the dominated tuples will be removed.
         * @param packedTuple the tuple to be added to the ParetoFront.
         * @return the builder for method chaining.
         */
        public Builder add(long packedTuple){

                int insertionIndex = 0;

                while ( insertionIndex < effectiveCapacity && packedTuple > currentParetoFrontTuples[insertionIndex]){

                    if (PackedCriteria.dominatesOrIsEqual(currentParetoFrontTuples[insertionIndex], packedTuple) && (packedTuple ) != (currentParetoFrontTuples[insertionIndex] & 0xFFFFFFFF00000000L) ){
                        return this;
                        //will not add anything if the one being added is dominated by another one in the array.
                    }
                    insertionIndex++;
                }

                //check if the new tuple dominates any other tuples in the latter part of the list
                int dst = insertionIndex;
                for (int src = insertionIndex; src < currentParetoFrontTuples.length; src += 1) {
                    if (currentParetoFrontTuples[src] == 0 || PackedCriteria.dominatesOrIsEqual(packedTuple, currentParetoFrontTuples[src]) ) continue;
                    if (dst != src) currentParetoFrontTuples[dst] = currentParetoFrontTuples[src];
                    dst += 1;
                }

                //create new array of lenght dst + 1 with the newly inserted value
                effectiveCapacity = dst+1;

                if (effectiveCapacity > capacity) capacity = (int)Math.ceil(1.5*capacity);
                long[] newArray = new long[capacity];
                System.arraycopy(currentParetoFrontTuples, 0, newArray, 0, insertionIndex);
                newArray[insertionIndex] = packedTuple;
                System.arraycopy(currentParetoFrontTuples, insertionIndex, newArray, insertionIndex + 1, dst - insertionIndex);
                currentParetoFrontTuples = newArray.clone();



            return this;
        }

        /**
         * Adds a tuple containing the given values to the ParetoFront in construction.
         * A tuple will only be added to the ParetoFront in construction if it is not dominated by any other tuple currently in the ParetoFront.
         * If the newly added tuple dominates any other tuple already present, the dominated tuples will be removed.
         * @param arrMins the arrival time in minutes from the origin
         * @param changes the number of changes
         * @param payload the payload attached to the tuple
         * @return the builder for method chaining
         */
        public Builder add(int arrMins, int changes, int payload){
            return add(PackedCriteria.pack(arrMins, changes, payload));
        }

        /**
         * Adds all the tuples of the builder in argument to the builder
         * A tuple will only be added to the ParetoFront in construction if it is not dominated by any other tuple currently in the ParetoFront.
         * If the newly added tuple dominates any other tuple already present, the dominated tuples will be removed.
         * @param that the builder containing the tuples to be added
         * @return the builder for method chaining
         */
        public Builder addAll(Builder that){
            that.forEach(this::add);
            return this;
        }

        /**
         * Builds the ParetoFront of the Builder
         * @return the ParetoFront containing all tuples of the Builder
         */
        public ParetoFront build(){
            long[] paretoFront = new long[effectiveCapacity];
            System.arraycopy(currentParetoFrontTuples, 0, paretoFront, 0, effectiveCapacity);
            return new ParetoFront(paretoFront.clone());
        }

        /**
         * All tuples in the ParetoFront Builder accepts the {@code LongConsumer} action
         * @param action the {@code LongConsumer} action to be accetped
         */
        public void forEach(LongConsumer action){
            for (int i = 0; i < effectiveCapacity; i++) {
                action.accept(currentParetoFrontTuples[i]);
            }
        }

        /**
         * Checks if, for all elements of {@code that} Builder, there exists an element of the Builder that dominates it
         * , after applying the given departure time.
         * @param that the Builder being checked
         * @param depMins the departure time to be applied
         * @return the builder for method chaining
         */
        public boolean fullyDominates(Builder that, int depMins){
            for (long thatL: that.currentParetoFrontTuples){
                boolean temp = false;
                for (int i = 0; i < effectiveCapacity; i++){
                    if (PackedCriteria.dominatesOrIsEqual(currentParetoFrontTuples[i], PackedCriteria.withDepMins(thatL, depMins))){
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
                sb.append(PackedCriteria.arrMins(l)).append(" | ").append(PackedCriteria.changes(l)).append(" | ").append(PackedCriteria.payload(l)).append("\n");

            }
            return sb.toString();
        }
    }
}
