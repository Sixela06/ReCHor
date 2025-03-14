package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.StationAliases;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static java.lang.Math.scalb;

public class BufferedStationAliases implements StationAliases {

    private final List<String> stringTable;
    private final StructuredBuffer strBuffer;
    public static final int ALIAS_ID = 0;
    public static final int STATION_NAME_ID = 1;
    public static final Structure STRUCTURE = new Structure(field(ALIAS_ID, U16), field(STATION_NAME_ID, U16));
    public static final double CONVERTOR = 360/(scalb(1,32));

    public BufferedStationAliases(List<String> stringTable, ByteBuffer buffer){
        this.stringTable = stringTable;
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public String alias(int id) {
        int aliasStringIndex = strBuffer.getU16(ALIAS_ID,id);
        return stringTable.get(aliasStringIndex);
    }

    @Override
    public String stationName(int id) {
        int stationNameStringIndex = strBuffer.getU16(STATION_NAME_ID,id);
        return stringTable.get(stationNameStringIndex);
    }

    @Override
    public int size() {
        return stringTable.size();
    }
}