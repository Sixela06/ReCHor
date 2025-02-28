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


}


