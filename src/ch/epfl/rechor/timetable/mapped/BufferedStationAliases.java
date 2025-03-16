package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.StationAliases;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;
import static java.lang.Math.scalb;

public final class BufferedStationAliases implements StationAliases {

    private final List<String> stringTable;
    private final StructuredBuffer strBuffer;
    public final int ALIAS_ID = 0;
    public final int STATION_NAME_ID = 1;
    public final Structure STRUCTURE = new Structure(field(ALIAS_ID, U16), field(STATION_NAME_ID, U16));
    public final double CONVERTOR = 360/(scalb(1,32));

    public BufferedStationAliases(List<String> stringTable, ByteBuffer buffer){
        this.stringTable =  List.copyOf(stringTable);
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