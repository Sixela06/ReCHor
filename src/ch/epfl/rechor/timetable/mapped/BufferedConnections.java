package ch.epfl.rechor.timetable.mapped;


import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.Connections;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.S32;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;

public final class BufferedConnections implements Connections {

    private final StructuredBuffer strBuffer;
    private final IntBuffer intBuffer;
    private final static int DEP_STOP_ID = 0;
    private final static int DEP_MINUTES = 1;
    private final static int ARR_STOP_ID = 2;
    private final static int ARR_MINUTES = 3;
    private final static int TRIP_POS_ID = 4;
    private final static Structure STRUCTURE_BUFFER = new Structure(field(DEP_STOP_ID,U16),field(DEP_MINUTES,U16),field(ARR_STOP_ID,U16),field(ARR_MINUTES,U16),field(TRIP_POS_ID,S32));

    /**
     * builds an instance that have access  to the flattened data of buffer (flattened connections) and succBuffer (flattened next connections)
     * @param buffer contains a list of connections
     * @param succBuffer contains the list next connections of buffer
     */
    public BufferedConnections(ByteBuffer buffer, ByteBuffer succBuffer){
        this.strBuffer = new StructuredBuffer(STRUCTURE_BUFFER,buffer);
        this.intBuffer = succBuffer.asIntBuffer();
    }



    @Override
    public int depStopId(int id) {
        return strBuffer.getU16(DEP_STOP_ID,id);
    }

    @Override
    public int depMins(int id) {
        return strBuffer.getU16(DEP_MINUTES,id);
    }

    @Override
    public int arrStopId(int id) {
        return strBuffer.getU16(ARR_STOP_ID,id);
    }

    @Override
    public int arrMins(int id) {
        return strBuffer.getU16(ARR_MINUTES,id);
    }

    @Override
    public int tripId(int id) {

        return Bits32_24_8.unpack24(strBuffer.getS32(TRIP_POS_ID,id));
    }

    @Override
    public int tripPos(int id) {
        return Bits32_24_8.unpack8(strBuffer.getS32(TRIP_POS_ID,id));
    }

    @Override
    public int nextConnectionId(int id) {
        return this.intBuffer.get(id);
    }

    @Override
    public int size() {
        return strBuffer.size();
    }
}
