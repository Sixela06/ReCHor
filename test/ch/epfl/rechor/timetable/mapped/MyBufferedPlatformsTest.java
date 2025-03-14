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

public class MyBufferedPlatformsTest {

    @Test
    void BufferedPlatformsWorks() {
        ByteBuffer byteBuffer = ByteBuffer.allocate(12);
        byteBuffer.put(new byte[]{
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x01, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x01});
        List<String> testString = List.of("1", "70", "Anet", "Ins", "Lausanne", "Losanna", "Palézieux");
        int LENGTHTESTSTRING = 7;

        BufferedPlatforms bufferedPlatforms = new BufferedPlatforms(testString, byteBuffer);

        assertEquals(bufferedPlatforms.size(), LENGTHTESTSTRING);
        assertEquals(bufferedPlatforms.name(0), "1");
        assertEquals(bufferedPlatforms.name(1), "70");
        assertEquals(bufferedPlatforms.name(2), "1");
        assertEquals(bufferedPlatforms.stationId(0),0);
        assertEquals(bufferedPlatforms.stationId(1),0);
        assertEquals(bufferedPlatforms.stationId(2),1);


    }
}