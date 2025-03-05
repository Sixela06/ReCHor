package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

public abstract class PackedCriteria {
    public static long pack(int arrMins, int changes, int payload){
        Preconditions.checkArgument(changes>>>7==0);
        Preconditions.checkArgument(arrMins>=-240);
        Preconditions.checkArgument(arrMins<2880);
        int minsOrigine = arrMins + 240;
        long l = ((((long) minsOrigine << 39) | ((long)changes << 32) ) | ((long) payload & 0xFFFFFFFFL));
        return l;
    }

    public static boolean hasDepMins(long criteria){
        return ((long)criteria>>>51 != 0);
    }

    public static int depMins(long criteria){
        Preconditions.checkArgument(hasDepMins(criteria));
        return 4095-((int)((long) criteria>>>51)+240);
    }

    public static int arrMins(long criteria){
        return ( (int) ( ( (long)criteria>>39 ) & 0b1111_1111_1111 ) - 240 );
    }


    public static int changes(long criteria){
        return  (int) ( ( (long)criteria>>>32 ) &0b111_1111 ) ;
    }

    public static int payload(long criteria){
        return (int)((long)(criteria & (long) 0xFF_FF_FF_FF));
    }

    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){
        Preconditions.checkArgument(( (hasDepMins(criteria1)&& hasDepMins(criteria2)) || (!hasDepMins(criteria1)&& !hasDepMins(criteria2)) ));
        if (hasDepMins(criteria1)&& hasDepMins(criteria2)) {
            return (depMins(criteria1) >= depMins(criteria2)) && (arrMins(criteria1) <= arrMins(criteria2)) && (changes(criteria1) <= changes(criteria2));
        }else{
            return  (arrMins(criteria1) <= arrMins(criteria2)) && (changes(criteria1) <= changes(criteria2));
        }
    }

    public static long withoutDepMins(long criteria){
        long masque = ((long)1 <<51)-1;
        return (criteria & masque);
    }

    public static long withDepMins(long criteria, int depMins1){
        long masque = (4095-(long)depMins1 -240 ) <<51;
        return (criteria | masque);
    }

    public static long withAdditionalChange(long criteria){
        return (criteria + ((long)1<<32));
    }

    public static long withPayload(long criteria, int payload1){
        return ((((long)criteria>>>32)<<32)| (long) payload1 & 0xFFFFFFFFL);
    }

}
