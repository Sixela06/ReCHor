package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static java.lang.Math.scalb;

public class BufferedPlatforms implements Platforms {

    private final List<String> stringTable;
    private final StructuredBuffer strBuffer;
    public static final int NAME_ID = 0;
    public static final int STATION_ID = 1;
    public static final Structure STRUCTURE = new Structure(field(STATION_ID,U16),field(NAME_ID,U16));
    public static final double CONVERTOR = 360/(scalb(1,32));

    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer){
        this.stringTable = stringTable;
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public String name(int id) {
        int platformNameStringIndex = strBuffer.getU16(NAME_ID,id);
        return stringTable.get(platformNameStringIndex);
    }

    @Override
    public int stationId(int id) {
        return strBuffer.getU16(STATION_ID,id);
    }

    @Override
    public int size() {
        return stringTable.size();
    }
}
