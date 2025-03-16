package ch.epfl.rechor.timetable.mapped;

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
    public final int NAME_ID = 0;
    public final int LON = 1;
    public final int LAT = 2;
    public final Structure STRUCTURE = new Structure(field(NAME_ID,U16),field(LON, S32), field(LAT, S32));
    public final double CONVERTOR = 360/(scalb(1,32));

    public BufferedStations(List<String> stringTable, ByteBuffer buffer){
        this.stringTable = List.copyOf(stringTable);
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public String name(int id) {
        int stationNameStringIndex = this.strBuffer.getU16(NAME_ID,id);
        return stringTable.get(stationNameStringIndex);
    }

    @Override
    public double longitude(int id) {
        int longitude = strBuffer.getS32(LON,id);
        return CONVERTOR*longitude;
    }

    @Override
    public double latitude(int id) {
        int latitude = strBuffer.getS32(LAT,id);
        return CONVERTOR*latitude;
    }

    @Override
    public int size() {
        return stringTable.size();
    }
}
