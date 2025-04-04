package ch.epfl.rechor;

/**
 * this abstract class gives methods to interact intervals packed in an integers. In this representation, the 24 first bytes gives the minimal of the interval and the 8 other bytes gives the length of the interval.
 */
public abstract class PackedRange {
    /**
     * this methode returns an int in which an interval is represented (from startInclusive til endExclusive). throws an IllegalArgumentException if the integers can't be packed as interval.
     * @param startInclusive represents the beginning of the interval
     * @param endExclusive represents the ending of the interval
     * @return returns an int that represents the interval as said in the definition of this class.
     */
    public static int pack(int startInclusive, int endExclusive){
        //int min = Math.min(startInclusive,(endExclusive-1));
        Preconditions.checkArgument(endExclusive >= startInclusive);
        Preconditions.checkArgument(startInclusive>>>24==0);
        int length = endExclusive-startInclusive;
        Preconditions.checkArgument(length>>>8==0);
        return ((startInclusive<<8)|length);
    }

    /**
     * this methode gives the length of a given interval.
     * @param interval is an  interval in the representation as said in the definition of this class.
     * @return returns the length of the interval
     */
    public static int length(int interval){
        return (interval&0b1111_1111);
    }
    public static int startInclusive(int interval) {
        return (interval>>>8);
    }

    /**
     * this method gives the endexclusive value of a given interval.
     * @param interval is an  interval in the representation as said in the definition of this class.
     * @return returns the endExclusive value of the interval.
     */
    public static int endExclusive(int interval){
        int start = startInclusive(interval);
        int longueur = length(interval);
        return start+longueur;
    }




}
