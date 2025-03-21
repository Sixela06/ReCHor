package ch.epfl.rechor;

public final class Preconditions {
    private Preconditions() {}

    /**
     *
     * @param shouldBeTrue
     * @throws IllegalArgumentException if {@code shouldBeTrue} is false
     */
    public static void checkArgument(boolean shouldBeTrue){
        if(!shouldBeTrue){
            throw new IllegalArgumentException();
        }
    }
    //lol
}
