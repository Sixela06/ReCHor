package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;
import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.S32;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static java.lang.Math.scalb;

public final class BufferedStations implements Stations {
    private final List<String> stringTable;
    private final StructuredBuffer strBuffer;
    private static final int NAME_ID = 0;
    private static final int LON = 1;
    private static final int LAT = 2;
    private static final Structure STRUCTURE = new Structure(field(NAME_ID,U16),field(LON, S32), field(LAT, S32));
    private static final double CONVERTOR = 360/(scalb(1,32));

    /**
     * Builds an instance giving access to the flattened data of the buffer using the stringTable to get the value referenced by the buffer's data
     * @param stringTable the stringtable used as the reference
     * @param buffer the buffer containing the flattened data
     */
    public BufferedStations(List<String> stringTable, ByteBuffer buffer){
        this.stringTable = List.copyOf(stringTable);
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public String name(int id) {
        Preconditions.checkArgument(id>=0 && this.size()>id);
        int stationNameStringIndex = this.strBuffer.getU16(NAME_ID,id);
        return stringTable.get(stationNameStringIndex);
    }

    @Override
    public double longitude(int id) {
        Preconditions.checkArgument(id>=0 && this.size()>id);
        int longitude = strBuffer.getS32(LON,id);
        return CONVERTOR*longitude;
    }

    @Override
    public double latitude(int id) {
        Preconditions.checkArgument(id>=0 && this.size()>id);
        int latitude = strBuffer.getS32(LAT,id);
        return CONVERTOR*latitude;
    }

    @Override
    public int size() {
        return strBuffer.size();
    }
}
