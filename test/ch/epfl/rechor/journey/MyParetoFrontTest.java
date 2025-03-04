package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class MyParetoFrontTest {
    long[] exampleTuples1 = {
            PackedCriteria.pack(480, 3, 0),
            PackedCriteria.pack(480, 4, 0),
            PackedCriteria.pack(484, 1, 0),
            PackedCriteria.pack(481, 2, -1),
            PackedCriteria.pack(482, 1, 0),
            PackedCriteria.pack(483, 0, 0),
             };

    long[] exampleTuples2 = {
            PackedCriteria.pack(480, 5, 0),
            PackedCriteria.pack(480, 4, 0),
            PackedCriteria.pack(480, 2, 0),
            PackedCriteria.pack(480, 3, 0),
            PackedCriteria.pack(470, 4, 0),
            PackedCriteria.pack(470, 4, 0),
            PackedCriteria.pack(470, 1, 0),
            PackedCriteria.pack(490, 0, 0)
    };



    @Test
    void addWorksWithGivenExample1(){
        ParetoFront.Builder builder = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples1.length; i++){
            builder.add(exampleTuples1[i]);
        }
        //System.out.println(builder.toString());
    }

    @Test
    void addWorksWithGivenExample2(){
        ParetoFront.Builder builder = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples2.length; i++){
            builder.add(exampleTuples2[i]);
        }
    }

    @Test
    void addWorksWith3dTuples(){
        ParetoFront.Builder builder = new ParetoFront.Builder();
        int[] depTimes = {300,300,325,325,280,280,350,350};
        for (int i = 0; i < exampleTuples1.length; i++){
            builder.add(PackedCriteria.withDepMins(exampleTuples1[i], depTimes[i]));
        }
    }

    @Test
    void isEmptyandClearWorks(){
        ParetoFront.Builder builder = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples1.length; i++){
            builder.add(exampleTuples1[i]);
        }
        assertFalse(builder.isEmpty());
        builder.clear();
        assertTrue(builder.isEmpty());
    }

    @Test
    void addAllWorksWithValidBuilder(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples1.length; i++){
            builder1.add(exampleTuples1[i]);
        }

        //System.out.println("Builder1 --------------------------------------------------");

        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples2.length; i++){
            builder2.add(exampleTuples2[i]);
        }

        //System.out.println("Builder2 --------------------------------------------------");

        //System.out.println("Starting ADDALL");

        builder2.addAll(builder1);

        //System.out.println(builder2.toString());

    }



    @Test
    void BuildWorks(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples1.length; i++){
            builder1.add(exampleTuples1[i]);
        }

        assertEquals(4, builder1.build().size() );
    }

    @Test
    void getWorks(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        for (int i = 0; i < exampleTuples1.length; i++){
            builder1.add(exampleTuples1[i]);
        }

        assertEquals(PackedCriteria.pack(482, 1, 0), builder1.build().get(482, 1));
    }

    @Test
    void FullyDominatesWorks(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        int[] depTimes = {300,300,325,325,280,280,350,350};
        for (int i = 0; i < exampleTuples1.length; i++){
            builder1.add(PackedCriteria.withDepMins(exampleTuples1[i], depTimes[i]));
        }


        assertFalse(builder1.fullyDominates(builder1, 0));

        long[] t1 = {
                PackedCriteria.withDepMins(PackedCriteria.pack(400, 3, 0), 200),
                PackedCriteria.withDepMins(PackedCriteria.pack(600, 2, 1), 230),
                PackedCriteria.withDepMins(PackedCriteria.pack(650, 2, 2), 230)
        };

        long[] t2 = {
                PackedCriteria.pack(500, 3, 0),
                PackedCriteria.pack(550, 3, 0)
        };

        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        for (long l : t1) {
            builder2.add(l);
        }

        ParetoFront.Builder builder3 = new ParetoFront.Builder();
        for (long l : t2) {
            builder3.add(l);
        }

//        System.out.println(builder2);
//        System.out.println(builder3);

        assertTrue(builder2.fullyDominates(builder3, 200));
    }




}
