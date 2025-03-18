package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

import java.util.ArrayList;
import java.util.List;

public class Structure {
    int[] fieldOffsets;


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



    public static Field field(int index, FieldType type) {
        return new Field(index, type);
    }

    public int totalSize(){
        int size = 0;
        for (int val : fieldOffsets) {
            size += val;
        }
        return size;
    }

    public int offset(int fieldIndex, int elementIndex){
        Preconditions.checkArgument(fieldIndex >= 0 && fieldIndex < fieldOffsets.length);
        int offset = elementIndex * totalSize();
        for (int i = 0; i < fieldIndex; i++) {
            offset += fieldOffsets[i];
        }
        return offset;
    }






    public enum FieldType{U8, U16, S32}

    public record Field(int index, FieldType type){
        public Field {
            if (type == null){
                throw new NullPointerException();
            }
        }
    }
}
