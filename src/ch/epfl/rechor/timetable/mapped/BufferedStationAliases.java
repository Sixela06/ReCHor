package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;
import ch.epfl.rechor.timetable.StationAliases;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;

public final class BufferedStationAliases implements StationAliases {

    private final List<String> stringTable;
    private final StructuredBuffer strBuffer;
    private static final int ALIAS_ID = 0;
    private static final int STATION_NAME_ID = 1;
    private static final Structure STRUCTURE = new Structure(field(ALIAS_ID, U16), field(STATION_NAME_ID, U16));

    /**
     * Builds an instance giving access to the flattened data of the buffer using the stringTable to get the value referenced by the buffer's data
     * @param stringTable the stringtable used as the reference
     * @param buffer the buffer containing the flattened data
     */
    public BufferedStationAliases(List<String> stringTable, ByteBuffer buffer){
        this.stringTable =  List.copyOf(stringTable);
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);
    }

    @Override
    public String alias(int id) {
        Preconditions.checkArgument(id>=0 && this.size()>id);
        int aliasStringIndex = strBuffer.getU16(ALIAS_ID,id);
        return stringTable.get(aliasStringIndex);
    }

    @Override
    public String stationName(int id) {
        Preconditions.checkArgument((id>=0 && this.size()>id));
        int stationNameStringIndex = strBuffer.getU16(STATION_NAME_ID,id);
        return stringTable.get(stationNameStringIndex);
    }

    @Override
    public int size() {
        return strBuffer.size();
    }
}