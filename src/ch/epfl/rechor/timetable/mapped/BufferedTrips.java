package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Trips;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static java.lang.Math.scalb;


public class BufferedTrips implements Trips {

    private final List<String> stringTable;
    private final StructuredBuffer strBuffer;
    public final int ROUTE_ID = 0;
    public final int DESTINATION_ID = 1;
    public final Structure STRUCTURE = new Structure(field(ROUTE_ID,U16),field(DESTINATION_ID,U16));

    /**
     * Builds an instance giving access to the flattened data of the buffer using the stringTable to get the value referenced by the buffer's data
     * @param stringTable the stringtable used as the reference
     * @param buffer the buffer containing the flattened data
     */
    public BufferedTrips(List<String> stringTable, ByteBuffer buffer){
        this.stringTable = List.copyOf(stringTable);
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public int routeId(int id) {
        return strBuffer.getU16(ROUTE_ID,id);
    }

    @Override
    public String destination(int id) {
        int destinationIdIndex = strBuffer.getU16(DESTINATION_ID,id);
        return stringTable.get(destinationIdIndex);
    }

    @Override
    public int size() {
        return strBuffer.size();
    }
}
