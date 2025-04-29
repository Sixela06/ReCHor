package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static java.lang.Math.scalb;

public final class BufferedPlatforms implements Platforms {

    private final List<String> stringTable;
    private final StructuredBuffer strBuffer;
    private static final int NAME_ID = 0;
    private static final int STATION_ID = 1;
    private static final Structure STRUCTURE = new Structure(field(NAME_ID,U16),field(STATION_ID,U16));
    /**
     * Builds an instance giving access to the flattened data of the buffer using the stringTable to get the value referenced by the buffer's data
     * @param stringTable the stringtable used as the reference
     * @param buffer the buffer containing the flattened data
     */
    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer){
        this.stringTable = List.copyOf(stringTable);
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public String name(int id) {
        Pr
        int platformNameStringIndex = strBuffer.getU16(NAME_ID,id);
        return stringTable.get(platformNameStringIndex);
    }

    @Override
    public int stationId(int id) {
        return strBuffer.getU16(STATION_ID,id);
    }

    @Override
    public int size() {
        return strBuffer.size();
    }
}
