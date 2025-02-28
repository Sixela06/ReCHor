package ch.epfl.rechor;

public class PackedRange {
    public static int pack(int startInclusive, int endExclusive){
        int min = Math.min(startInclusive,(endExclusive-1));
        Preconditions.checkArgument(min>>24==0);
        int longueur = Math.max(startInclusive,(endExclusive-1))-min;
        Preconditions.checkArgument(longueur>>8==0);
        return ((min<<8)|longueur);
    }
    public static int length(int interval){
        Preconditions.checkArgument(interval>>32==0);
        return (interval&0b1111_1111);
    }
    public static int startInclusive(int interval) {
        Preconditions.checkArgument(interval >> 32 == 0);
        return (interval>>8);
    }

    public static int endExclusive(int interval){
        int start = startInclusive(interval);
        int longueur = length(interval);
        return start+longueur;
    }







}
