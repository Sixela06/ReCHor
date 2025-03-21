package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

public class MyBufferedTripsTest {

    @Test
    void BufferedTripsWorks(){

        ByteBuffer byteBuffer = ByteBuffer.allocate(4);
        byteBuffer.put(new byte[]{
                0x00,0x01,   0x00,0x05});
        List<String> testString = List.of("0","1","2","3","4","Vevey");

        String destination = "Vevey";
        int ROUTE_ID = 1;
        BufferedTrips bufferedTrips = new BufferedTrips(testString,byteBuffer);
        assertEquals(bufferedTrips.destination(0),destination);
        assertEquals(bufferedTrips.size(),bufferedTrips.size());
        assertEquals(bufferedTrips.routeId(0),ROUTE_ID);

    }


}