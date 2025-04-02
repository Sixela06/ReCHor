package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import ch.epfl.rechor.timetable.Routes;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U8;
import static ch.epfl.rechor.timetable.mapped.Structure.field;

public final class BufferedRoutes implements Routes {
    private static final int NAME_ID = 0;
    private static final int KIND = 1;
    private static final Structure STRUCTURE = new Structure(field(NAME_ID, U16), field(KIND, U8));
    private final StructuredBuffer strBuffer;
    private final List<String> stringTable;

    /**
     * Builds an instance giving access to the flattened data of the buffer using the stringTable to get the value referenced by the buffer's data
     * @param stringTable the stringtable used as the reference
     * @param buffer the buffer containing the flattened data
     */
    public BufferedRoutes(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable =  List.copyOf(stringTable);
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public Vehicle vehicle(int id) {
        return Vehicle.values()[strBuffer.getU8(KIND, id)];
    }

    @Override
    public String name(int id) {
        return stringTable.get(strBuffer.getU16(NAME_ID, id));
    }

    @Override
    public int size() {
        return strBuffer.size();
    }
}
