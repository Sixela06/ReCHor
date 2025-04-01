package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

public abstract class PackedCriteria {

    /**
     * packs an arrival time, the number of changes and a payload into a {@code long}
     * @param arrMins the arrival time in minutes
     * @param changes the number of changes
     * @param payload a payload
     * @return a {@code long} containing the arrival time, the number of changes and a paylaod
     */
    public static long pack(int arrMins, int changes, int payload){
        Preconditions.checkArgument(changes>>>7==0);
        Preconditions.checkArgument(arrMins>=-240);
        Preconditions.checkArgument(arrMins<2880);
        int minsOrigine = arrMins + 240;
        long l = ((((long) minsOrigine << 39) | ((long)changes << 32) ) | ((long) payload & 0xFFFFFFFFL));
        return l;
    }

    /**
     * Checks if the criteria has a non-null departure time
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return {@code true}  if the criteria has a departure time.
     * {@code false} otherwise
     */
    public static boolean hasDepMins(long criteria){
        return ((long)criteria>>>51 != 0);
    }

    /**
     * Gets the departure time packed in the criteria of type {@code long}
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return the departure time in minutes
     * @throws IllegalArgumentException if the {@param criteria} passed does not have a departure time.
     */
    public static int depMins(long criteria){
        Preconditions.checkArgument(hasDepMins(criteria));
        return 4095-((int)((long) criteria>>>51)+240);
    }

    /**
     * Gets the arrival time packed in the criteria of type {@code long}
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return the arrival time in minutes
     */
    public static int arrMins(long criteria){
        return ( (int) ( ( (long)criteria>>39 ) & 0b1111_1111_1111 ) - 240 );
    }

    /**
     * Gets the number of changes in the criteria of type {@code long}
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return the number of changes
     */
    public static int changes(long criteria){
        return  (int) ( ( (long)criteria>>>32 ) &0b111_1111 ) ;
    }

    /**
     * Gets the payload attached to the criteria
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return a payload of type {@code int}
     */
    public static int payload(long criteria){
        return (int)((long)(criteria & (long) 0xFF_FF_FF_FF));
    }

    /**
     * Checks if criteria1 dominates or is equal to criteria 2
     *
     * @param criteria1 a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @param criteria2 a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return {@code true} if criteria 1 dominates or is equal to criteria 2 {@code false} otherwise
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){
        Preconditions.checkArgument(( (hasDepMins(criteria1)&& hasDepMins(criteria2)) || (!hasDepMins(criteria1)&& !hasDepMins(criteria2)) ));
        if (hasDepMins(criteria1)&& hasDepMins(criteria2)) {
            return (depMins(criteria1) >= depMins(criteria2)) && (arrMins(criteria1) <= arrMins(criteria2)) && (changes(criteria1) <= changes(criteria2));
        }else{
            return  (arrMins(criteria1) <= arrMins(criteria2)) && (changes(criteria1) <= changes(criteria2));
        }
    }

    /**
     *
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return the same {@code long} as {@code criteria} but without the departure minutes
     */
    public static long withoutDepMins(long criteria){
        long masque = ((long)1 <<51)-1;
        return (criteria & masque);
    }

    /**
     *
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @param depMins1 the departure time to be stored
     * @return returns the same {@code long} as {@code criteria} but with the departure minutes packed
     */
    public static long withDepMins(long criteria, int depMins1){
        long masque = (4095-(long)depMins1 -240 ) <<51;
        return (criteria | masque);
    }


    /**
     *
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @return the same criteria but with 1 more change
     */
    public static long withAdditionalChange(long criteria){
        return (criteria + ((long)1<<32));
    }


    /**
     *
     * @param criteria a {@code long} containing a departure time (optional), an arrival time, the number of changes and a payload
     * @param payload1 the payload to be packed
     * @return a {@code long} with the same criteria but with the payload {@code payload1} packed in the 32LSB
     */
    public static long withPayload(long criteria, int payload1){
        return ((((long)criteria>>>32)<<32)| (long) payload1 & 0xFFFFFFFFL);
    }

}
