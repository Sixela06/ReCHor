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

public class MyBufferedConectionsTest {

//    @Test
//    void BufferedConnectionsWorks(){
//        ByteBuffer buffer = ByteBuffer.allocate(12);
//        buffer.put(new byte[]{ 0x00, 0x00,    0x00, 0x0f,   0x00,0x01,    0x00,0x1e,    0x02,0x03,0x02,    0x03});
//        ByteBuffer succBuffer = ByteBuffer.allocate(4);
//        succBuffer.put(new byte[]{0x00, 0x00,0x00,0x04});
//        buffer.flip();
//        succBuffer.flip();
//        BufferedConnections bufferedConnections = new BufferedConnections((ByteBuffer) buffer,(ByteBuffer) succBuffer);
//        int DEP_STOP_ID = 0;
//        int DEP_MINUTES = 15;
//        int ARR_STOP_ID = 1;
//        int ARR_MINUTES = 30;
//        int TRIP_ID = 2;
//        int TRIP_POS = 3;
//        int NEXT_CONNECTION_ID = 4;
//        assertEquals(bufferedConnections.depStopId(0),DEP_STOP_ID);
//        assertEquals(bufferedConnections.depMins(0),DEP_MINUTES);
//        assertEquals(bufferedConnections.arrStopId(0),ARR_STOP_ID);
//        assertEquals(bufferedConnections.arrMins(0),ARR_MINUTES);
//        assertEquals(bufferedConnections.tripId(0),TRIP_ID);
//        assertEquals(bufferedConnections.tripPos(0),TRIP_POS);
//        assertEquals(bufferedConnections.nextConnectionId(0),NEXT_CONNECTION_ID);
//        assertEquals(bufferedConnections.size(),bufferedConnections.size());
//    }

}
