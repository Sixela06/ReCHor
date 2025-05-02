package ch.epfl.rechor.timetable.mapped;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;
import java.util.List;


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
    }
}
