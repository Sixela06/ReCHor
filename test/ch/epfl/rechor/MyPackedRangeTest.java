package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MyPackedRangeTest {
    @Test
    void packThrowsException_A() {
        assertThrows(IllegalArgumentException.class, () -> {PackedRange.pack(0, 256); });
        assertThrows(IllegalArgumentException.class, () -> {PackedRange.pack((int) Math.pow(2,24), 10); });
        assertThrows(IllegalArgumentException.class, () -> {PackedRange.pack((int) Math.pow(2,24), (int)  Math.pow(2,24)+256); });
    }


    @Test
    void packWorks_A(){
        assertEquals(0b000000000000010011010010_00101100, PackedRange.pack(1234, 1278));
        assertEquals(0b000000000000000000000000_11111111, PackedRange.pack(0, 255));
        assertEquals(0b000000000000000000000000_00000000, PackedRange.pack(0, 0) );
        assertEquals(0b111111111111111111111111_00000000, PackedRange.pack(0b111111111111111111111111, 0) );
    }

    @Test
    void lengthWorks_A(){
        assertEquals(44, PackedRange.length(0b000000000000010011010010_00101100));
        assertEquals(0, PackedRange.length(0b000000000000000000000000_00000000));
        assertEquals(255, PackedRange.length(0b000000000000000000000000_11111111));
        assertEquals(0b11011011, PackedRange.length(0b100110000000000000011001_11011011));
    }


    @Test
    void startInclusiveWorks_A(){
        assertEquals(1234, PackedRange.startInclusive(0b000000000000010011010010_00101100));
        assertEquals(0, PackedRange.startInclusive(0b000000000000000000000_00000000));
        assertEquals(0b111111111111111111111111, PackedRange.startInclusive(0b111111111111111111111111_00000000));
        assertEquals(0b100110000000000000011001, PackedRange.startInclusive(0b100110000000000000011001_11011011));
    }

    @Test
    void endInclusiveWorks_A(){
        assertEquals(1278, PackedRange.endExclusive(0b000000000000010011010010_00101100));
        assertEquals(0, PackedRange.endExclusive(0b000000000000000000000_00000000));
        assertEquals(0b111111111111111111111111, PackedRange.endExclusive(0b111111111111111111111111_00000000));
        assertEquals(503, PackedRange.endExclusive(0b000000000000000110010000_01100111));
    }










}
