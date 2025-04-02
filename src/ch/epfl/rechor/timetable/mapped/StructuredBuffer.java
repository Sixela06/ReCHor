package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

import java.nio.ByteBuffer;



public class StructuredBuffer {

    private final ByteBuffer buffer;
    private final Structure structure;

    /**
     * Builds a structured table of the given structure with the data of the buffer
     * @param structure the {@code Structure} given to the data
     * @param buffer the buffer containing the data
     */
    public StructuredBuffer(Structure structure, ByteBuffer buffer) {
        Preconditions.checkArgument(buffer.capacity() % structure.totalSize() == 0);
        this.structure = structure;
        this.buffer = buffer;
    }

    /**
     *
     * @return the number of elements contained
     */
    public int size(){
        return buffer.capacity() / structure.totalSize() ;
    }

    /**
     * Gets the unsigned 8 bit {@code int} at the given fieldIndex and elementIndex
     * @param fieldIndex the fieldIndex in the structure
     * @param elementIndex the elementIndex in the structure
     * @throws IndexOutOfBoundsException if the fieldIndex or the elementIndex is invalid
     * @return the unsigned 8 bit int at the corresponding position
     */
    public int getU8(int fieldIndex, int elementIndex){
        return Byte.toUnsignedInt(buffer.get(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Gets the unsigned 16 bit {@code int} at the given fieldIndex and elementIndex
     * @param fieldIndex the fieldIndex in the structure
     * @param elementIndex the elementIndex in the structure
     * @throws IndexOutOfBoundsException if the fieldIndex or the elementIndex is invalid
     * @return the unsigned 16 bit int at the corresponding position
     */
    public int getU16(int fieldIndex, int elementIndex){
        return Short.toUnsignedInt(buffer.getShort(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Gets the signed 32 bit {@code int} at the given fieldIndex and elementIndex
     * @param fieldIndex the fieldIndex in the structure
     * @param elementIndex the elementIndex in the structure
     * @throws IndexOutOfBoundsException if the fieldIndex or the elementIndex is invalid
     * @return the signed 32 bit int at the corresponding position
     */
    public int getS32(int fieldIndex, int elementIndex){
        return buffer.getInt(structure.offset(fieldIndex, elementIndex));
    }
}
