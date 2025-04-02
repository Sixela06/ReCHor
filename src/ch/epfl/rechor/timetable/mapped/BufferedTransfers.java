package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Platforms;
import ch.epfl.rechor.timetable.Transfers;

import java.nio.ByteBuffer;
import java.util.NoSuchElementException;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U8;
import static ch.epfl.rechor.timetable.mapped.Structure.field;

public final class BufferedTransfers implements Transfers {
    private final StructuredBuffer strBuffer;
    private final int DEP_STATION_ID = 0;
    private final int ARR_STATION_ID = 1;
    private final int TRANSFER_MINUTES = 2;
    private final Structure STRUCTURE = new Structure(field(DEP_STATION_ID, U16), field(ARR_STATION_ID, U16), field(TRANSFER_MINUTES, U8));
    private final int[] stationTransferIntervals;

    /**
     * Builds an instance giving access to the flattened data of the buffer
     * @param buffer the buffer containing the flattened data
     */
    public BufferedTransfers(ByteBuffer buffer) {
        this.strBuffer = new StructuredBuffer(STRUCTURE,buffer);

        int tableSize = 1;
        for (int i = 1; i < strBuffer.size(); i++) {
            if (strBuffer.getU16(ARR_STATION_ID, i) != strBuffer.getU16(ARR_STATION_ID, i-1)) {
                tableSize++;
            }
        }
        stationTransferIntervals = new int[tableSize];


        int startIndex = 0;
        for (int i = 1; i < strBuffer.size(); i++) {
            if (strBuffer.getU16(ARR_STATION_ID, i) != strBuffer.getU16(ARR_STATION_ID, i-1) || i == strBuffer.size()-1) {
                stationTransferIntervals[strBuffer.getU16(ARR_STATION_ID, i-1)] = PackedRange.pack(startIndex, i == strBuffer.size()-1 ? i+1 : i );
                startIndex = i;
            }
        }
    }


    @Override
    public int depStationId(int id) {
        return strBuffer.getU16(DEP_STATION_ID,id);
    }

    @Override
    public int arrivingAt(int stationId) {
        return stationTransferIntervals[stationId];
    }

    @Override
    public int minutesBetween(int depStationId, int arrStationId) {
        int interval = arrivingAt(arrStationId);
        int index = PackedRange.startInclusive(interval);
        while (index < PackedRange.endExclusive(interval) && strBuffer.getU16(DEP_STATION_ID, index) != depStationId) {
            index++;
        }
        if (index == PackedRange.endExclusive(interval)) {
            throw new NoSuchElementException();
        } else {
            return strBuffer.getU8(TRANSFER_MINUTES, index);
        }
    }

    @Override
    public int minutes(int id) {
        return strBuffer.getU8(TRANSFER_MINUTES,id);
    }

    @Override
    public int size() {
        return strBuffer.size();
    }
}
