package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MyPackedRangeTest {
    @Test
    void packWorks_A(){
        assertEquals(0b01010110011100101101110000101011, Bits32_24_8.pack(0b010101100111001011011100,0b00101011));
        assertEquals(0b01100011110101011001001110010101 , Bits32_24_8.pack(0b011000111101010110010011  ,0b10010101  ));
        assertEquals(0b00000000000000000000000000000000 , Bits32_24_8.pack(0b000000000000000000000000, 0b000000000));
        assertEquals(0b11111111111111111111111111111111 , Bits32_24_8.pack(0b111111111111111111111111  ,0b11111111));
    }






}
