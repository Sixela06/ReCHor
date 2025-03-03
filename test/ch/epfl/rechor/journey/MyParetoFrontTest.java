package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

public class MyParetoFrontTest {
    int payload1 = 0b10100101101001011010010110100101;
    long[] exampleTuples1 = {
            PackedCriteria.pack(480, 3, payload1),
            PackedCriteria.pack(480, 4, 0),
            PackedCriteria.pack(484, 1, 0),
            PackedCriteria.pack(481, 2, -1),
            PackedCriteria.pack(482, 1, payload1),
            PackedCriteria.pack(483, 0, payload1),
             };



    @Test
    void addWorksWithGivenExample1(){
        ParetoFront.Builder builder = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples1.length; i++){
            builder.add(exampleTuples1[i]);
        }

        //System.out.println(builder.toString());
    }




}
