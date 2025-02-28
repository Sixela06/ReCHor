package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class MyPackedCriteriaTest {

    @Test
    void packWorks(){
        assertEquals((((long)240<<39) + 0b1),PackedCriteria.pack(0,0,0b1));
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
    void withoutDepMinsWorks(){

    }






}


