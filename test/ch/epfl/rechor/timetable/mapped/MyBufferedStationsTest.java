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

public class MyBufferedStationsTest {


    @Test
    void BufferedStationsWorks(){
        ByteBuffer byteBuffer = ByteBuffer.allocate(20);
        byteBuffer.put(new byte[]{
                0x00, 0x04,     0x04, (byte) 0xb6, (byte) 0xca,0x14,   0x21, 0x14, 0x1f, (byte) 0xa1,
                0x00, 0x06,     0x04, (byte) 0xdc, (byte) 0xcc,0x12,   0x21, 0x18, (byte) 0xda, 0x03});
        List<String> testString = List.of("1","70","Anet","Ins","Lausanne","Losanna","Palézieux");
        int LENGTHTESTSTRING = 7;
        double longitudeLausanne = 6.629092;
        double latitudeLausanne = 46.516792;
        double longitudePalezieux = 6.837875;
        double latitudePalezieux = 46.542764;

        BufferedStations bufferedStations = new BufferedStations(testString,byteBuffer);

//        assertEquals(bufferedStations.name(0),"Lausanne");
//        assertEquals(bufferedStations.latitude(0),latitudeLausanne,0.00001);
//        assertEquals(bufferedStations.longitude(0),longitudeLausanne,0.00001);
//        assertEquals(bufferedStations.size(),LENGTHTESTSTRING,0.00001);
//        assertEquals(bufferedStations.latitude(1),latitudePalezieux,0.00001);
//        assertEquals(bufferedStations.longitude(1),longitudePalezieux,0.00001);
//        assertEquals(bufferedStations.name(1),"Palézieux");
        
    }
}