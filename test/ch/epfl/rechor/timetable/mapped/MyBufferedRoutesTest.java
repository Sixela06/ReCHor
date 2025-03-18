package ch.epfl.rechor.timetable.mapped;

import static org.junit.jupiter.api.Assertions.*;

import ch.epfl.rechor.journey.Vehicle;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

public class MyBufferedRoutesTest {

    private static final List<String> STRING_TABLE_1 =
            List.of("m1", "m2", "705", "701");

    private static ByteBuffer byteBuffer(String hex) {
        return ByteBuffer
                .wrap(HexFormat.ofDelimiter(" ").parseHex(hex))
                .asReadOnlyBuffer();
    }

    private static final ByteBuffer ROUTES_1 =
            byteBuffer("00 00 00 00 01 01 00 02 02 00 03 03 00 00 04 00 00 06");

    private static final BufferedRoutes br1  = new BufferedRoutes(STRING_TABLE_1, ROUTES_1);


    @Test
    void sizeWorks(){
        assertEquals(6, br1.size());
    }


    @Test
    void vehiculeWorks(){
        assertEquals(Vehicle.TRAM, br1.vehicle(0));
        assertEquals(Vehicle.METRO, br1.vehicle(1));
        assertEquals(Vehicle.TRAIN, br1.vehicle(2));
        assertEquals(Vehicle.BUS, br1.vehicle(3));
        assertEquals(Vehicle.FERRY, br1.vehicle(4));
        assertEquals(Vehicle.FUNICULAR, br1.vehicle(5));
    }


    @Test
    void nameWorks(){
        for (int i = 0; i < STRING_TABLE_1.size(); i++) {
            assertEquals(STRING_TABLE_1.get(i), br1.name(i));
        }

    }
}
