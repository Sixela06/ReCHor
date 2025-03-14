package ch.epfl.rechor.timetable.mapped;


import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.*;
import java.nio.channels.FileChannel;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.S32;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import ch.epfl.rechor.timetable.mapped.BufferedStations;


public class MyBufferedStationAliasesTest {
    public ByteBuffer toByteBuffer(String octetsArray){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        return ByteBuffer.wrap(bytes);

    }

    @Test
    void BufferedStationsAliasWorks(){
        ByteBuffer byteBuffer = toByteBuffer("00 04 04 b6 ca 14 21 14 1f a1 00 06 04 dc cc 12 21 18 da 03");
        List<String> testString = List.of(" "," "," ","Lausanne"," ");
        assertInstanceOf(ByteBuffer.class, byteBuffer);
        assertInstanceOf(List.class, testString);
        int LENGTHTESTSTRING = 5;
        double longitude = 6.629092;
        double latitude = 46.516792;
        BufferedStations bufferedStations = new BufferedStations(testString,byteBuffer);
//        assertEquals(bufferedStations.name(4),"Lausanne");
//        assertEquals(bufferedStations.latitude(4),latitude);
//        assertEquals(bufferedStations.longitude(4),longitude);
//        assertEquals(bufferedStations.size(),LENGTHTESTSTRING);

    }
}
