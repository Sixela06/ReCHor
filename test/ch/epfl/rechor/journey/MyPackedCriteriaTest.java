package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class MyPackedCriteriaTest {

    @Test
    void packWorks(){
        assertEquals((((long)240<<39) + 0b1),PackedCriteria.pack(0,0,0b1));
        assertEquals(( ( (long) 0b0_000000000000_000100101110_0000010) << 32), PackedCriteria.pack(62,2,0b0));;
    }

    @Test
    void hasDepMinsWorks(){
        assertTrue(PackedCriteria.hasDepMins((long) 0b1111_1111_1111 << 51));
    }

    @Test
    void depMinsWorks(){
        assertEquals(3854,PackedCriteria.depMins(1L<<51));
    }

    @Test
    void arrMinsWorks(){
        assertEquals(-239,PackedCriteria.arrMins(1L<<39));
    }



    @Test
    void changesWorks(){
        assertEquals(0b101, PackedCriteria.changes(0b101L<<32));
    }

    @Test
    void dominatesOrIsEqualWorks(){
        assertTrue(PackedCriteria.dominatesOrIsEqual(0L,0L));
    }

    @Test
    void withPayloadWorks(){
        assertEquals(( ((long) 0b0_100000000000_000100101110_0000010) << 32) | 0b00000000000000001111111111111111, PackedCriteria.withPayload((( (long) 0b0_100000000000_000100101110_0000010) << 32),
                            0b00000000000000001111111111111111));
    }

    @Test
    void withAdditionalChangeWorks(){
        assertEquals(((long) 0b0_100000000000_000100101110_0000011) << 32, PackedCriteria.withAdditionalChange(((long) 0b0_100000000000_000100101110_0000010) << 32));
    }



    @Test
    void withoutDepMinsWorks(){
        assertEquals(((long) 0b0_000000000000_100100101110_0000010) << 32, PackedCriteria.withoutDepMins(((long) 0b0_110000011101_100100101110_0000010) << 32));
    }


//    @Test
//    void withDepMinsWorks(){
//        assertEquals(((long) 0b0_110000011101_000100101110_0000010) << 32, PackedCriteria.withDepMins(((long) 0b0_110000011101_000100101110_0000010) << 32, 994));
//    }

    @Test
    void payloadWorks(){
        assertEquals(0b00000000000000001111111111111111,
                PackedCriteria.payload(( ((long) 0b0_100000000000_000100101110_0000010) << 32) | 0b00000000000000001111111111111111)
        );
    }











}


