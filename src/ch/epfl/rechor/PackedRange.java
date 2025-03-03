package ch.epfl.rechor;

public abstract class PackedRange {
    public static int pack(int startInclusive, int endExclusive){
        //int min = Math.min(startInclusive,(endExclusive-1));
        Preconditions.checkArgument(endExclusive >= startInclusive);
        Preconditions.checkArgument(startInclusive>>>24==0);
        int length = endExclusive-startInclusive;
        Preconditions.checkArgument(length>>>8==0);
        return ((startInclusive<<8)|length);
    }

    public static int length(int interval){
        return (interval&0b1111_1111);
    }
    public static int startInclusive(int interval) {
        return (interval>>>8);
    }

    public static int endExclusive(int interval){
        int start = startInclusive(interval);
        int longueur = length(interval);
        return start+longueur;
    }







}
