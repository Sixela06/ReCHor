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


    @Test
    void BufferedStationAliasesWorks(){
        ByteBuffer byteBuffer = ByteBuffer.allocate(8);
        byteBuffer.put(new byte[]{
                0x00, 0x05, 0x00, 0x04,
                0x00, 0x02, 0x00, 0x03});
        List<String> testString = List.of("1","70","Anet","Ins","Lausanne","Losanna","Palézieux");
        int LENGTHTESTSTRING = 7;

        BufferedStationAliases bufferedStationAliases = new BufferedStationAliases(testString,byteBuffer);

        assertEquals(bufferedStationAliases.alias(0),"Losanna");
        assertEquals(bufferedStationAliases.alias(1),"Anet");
        assertEquals(bufferedStationAliases.stationName(0),"Lausanne");
        assertEquals(bufferedStationAliases.stationName(1),"Ins");
        assertEquals(bufferedStationAliases.size(),LENGTHTESTSTRING);
    }
}
