package ch.epfl.rechor.timetable.mapped;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;
import java.util.List;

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

        assertEquals(bufferedPlatforms.name(0), "1");
        assertEquals(bufferedPlatforms.name(1), "70");
        assertEquals(bufferedPlatforms.name(2), "1");
        assertEquals(bufferedPlatforms.stationId(0),0);
        assertEquals(bufferedPlatforms.stationId(1),0);
        assertEquals(bufferedPlatforms.stationId(2),1);


    }
}