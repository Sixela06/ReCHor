package ch.epfl.rechor;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class MyBits32_24_8Test {




    @Test
    void packThrowsException_A() {
        assertThrows(IllegalArgumentException.class, () -> {Bits32_24_8.pack(10, 256); });
        assertThrows(IllegalArgumentException.class, () -> {Bits32_24_8.pack((int) Math.pow(2,24), 10); });
        assertThrows(IllegalArgumentException.class, () -> {Bits32_24_8.pack((int) Math.pow(2,24), 256); });
    }

    @Test
    void packWorks_A(){
        assertEquals(0b01010110011100101101110000101011, Bits32_24_8.pack(0b010101100111001011011100,0b00101011));
        assertEquals(0b11100011110101011001001110010101 , Bits32_24_8.pack(0b111000111101010110010011  ,0b10010101  ));
        assertEquals(0b00000000000000000000000000000000 , Bits32_24_8.pack(0b000000000000000000000000, 0b00000000));
        assertEquals(0b11111111111111111111111111111111 , Bits32_24_8.pack(0b111111111111111111111111  ,0b11111111));
    }

    @Test
    void unpack24Works_A(){
        assertEquals(0b010101100111001011011100, Bits32_24_8.unpack24(0b01010110011100101101110000101011));
        assertEquals(0b111000111101010110010011, Bits32_24_8.unpack24(0b11100011110101011001001110010101  ));
        assertEquals(0b111111111111111111111111, Bits32_24_8.unpack24(0b11111111111111111111111111111111 ));
        assertEquals(0b000000000000000000000000, Bits32_24_8.unpack24(0b00000000000000000000000000000000 ));

    }

    @Test
    void unpack8Works_A(){
        assertEquals(0b00101011, Bits32_24_8.unpack8(0b01010110011100101101110000101011));
        assertEquals(0b10010101, Bits32_24_8.unpack8(0b01100011110101011001001110010101));
        assertEquals(0b00000000, Bits32_24_8.unpack8(0b00000000000000000000000000000000));
        assertEquals(0b11111111, Bits32_24_8.unpack8(0b11111111111111111111111111111111));

    }



}
