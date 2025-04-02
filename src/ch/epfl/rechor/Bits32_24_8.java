package ch.epfl.rechor;

public abstract class Bits32_24_8 {

    /**
     * packs a 24 bit int and an 8 bit int into a single standard 32 bit int where {@code bits24} is packed in the
     * 24 MSB and {@code bits8} in the 8 LSB
     * @param bits24 the 24 bit int to be packed
     * @param bits8 the 8 bit int to be packed
     * @throws IllegalArgumentException if {@code bits24} is value is higher than 24 bits
     * @throws IllegalArgumentException if {@code bits8} is value is higher than 8 bits
     * @return returns an int containing {@code bits24} and {@code bit8}
     */
    public static int pack(int bits24, int bits8){
        Preconditions.checkArgument(bits24>>>24==0);
        Preconditions.checkArgument(bits8>>>8==0);
        return ((bits24 << 8) | (bits8));
    }


    /**
     *
     * @param bits32 the 32 bit int containing a 24 bit and 8 bit int
     * @return the 24 bit int packed in the 24 first bits of {@code bits32}
     */
    public static int unpack24(int bits32){
        return (bits32>>>8);
    }

    /**
     *
     * @param bits32 the 32 bit int containing a 24 bit and 8 bit int
     * @return the 8 bit int packed in the 8 last bits of {@code bits32}
     */
    public static int unpack8(int bits32){
        return (bits32 & 0b1111_1111);
    }

}
