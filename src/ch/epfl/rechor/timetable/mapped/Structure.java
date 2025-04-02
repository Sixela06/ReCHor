package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

import java.util.ArrayList;
import java.util.List;

public class Structure {
    private final int[] fieldOffsets;

    /**
     * Builds a {@code Structure} with the specified fields
     * @param fields the fields of the structure
     * @throws IllegalArgumentException if the fields' index does not correspond to its position in the Structure
     */
    public Structure(Field... fields) {
        int i = 0;
        fieldOffsets = new int[fields.length];
        for (Field field : fields) {
            Preconditions.checkArgument(field.index() == i);
            switch (field.type()) {
                case U8:
                    fieldOffsets[i]++;
                    break;
                case U16:
                    fieldOffsets[i] += 2;
                    break;

                case S32:
                    fieldOffsets[i] += 4;
                    break;
            }

            i++;
        }

    }


    /**
     * Builds a field of given index and fieldType
     * @param index the index associated to the field
     * @param type the type of the field
     * @return
     */
    public static Field field(int index, FieldType type) {
        return new Field(index, type);
    }

    /**
     *
     * @return the total size, in bytes, of the structure
     */
    public int totalSize(){
        int size = 0;
        for (int val : fieldOffsets) {
            size += val;
        }
        return size;
    }

    /**
     *
     * @param fieldIndex the index of the field
     * @param elementIndex the index of the element in the structure
     * @throws IllegalArgumentException if the fieldIndex is invalid
     * @return the index, in the flattened data, of the first byte of index fieldIndex of the element of index elementIndex
     * in the structure
     */
    public int offset(int fieldIndex, int elementIndex){
        Preconditions.checkArgument(fieldIndex >= 0 && fieldIndex < fieldOffsets.length);
        int offset = elementIndex * totalSize();
        for (int i = 0; i < fieldIndex; i++) {
            offset += fieldOffsets[i];
        }
        return offset;
    }


    /**
     * Represents the different Field Types available. Each value corresponds to the amount of bits the data of the field takes
     * U8 - 8 bits processed as an unsigned int ranging from 0 (included) to 256 (excluded)
     * U16 - 16 bits processed as an unsigned int ranging from 0 (included) to 65536 (excluded)
     * S32 - 32 bits processed as a signed int ranging from -2147483648 (included) to 2147483648 (excluded)
     */
    public enum FieldType{U8, U16, S32}

    /**
     * Builds a field of given index and fieldType
     * @param index
     * @param type
     */
    public record Field(int index, FieldType type){
        public Field {
            if (type == null){
                throw new NullPointerException();
            }
        }
    }
}
