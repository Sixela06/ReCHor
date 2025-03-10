package ch.epfl.rechor.timetable.mapped;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MyStructureTest {

    @Test
    void fieldWorks(){
        assertEquals(new Structure.Field(0, Structure.FieldType.U8), Structure.field(0, Structure.FieldType.U8));
        assertEquals(new Structure.Field(1, Structure.FieldType.U16), Structure.field(1, Structure.FieldType.U16));
        assertEquals(new Structure.Field(0, Structure.FieldType.S32), Structure.field(0, Structure.FieldType.S32));
    }

    @Test
    void fieldThrowsIllegalArgumentException(){
        assertThrows(IllegalArgumentException.class, () -> {Structure.field(0, null);});
    }

    @Test
    void structureConstructorThrowsIllegalArgumentException(){
        assertThrows(IllegalArgumentException.class, () -> {
            new Structure(Structure.field(1, Structure.FieldType.U8), Structure.field(0, Structure.FieldType.U8));
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Structure(Structure.field(0, Structure.FieldType.U8), Structure.field(1, Structure.FieldType.U8), Structure.field(3, Structure.FieldType.U8));
        });

    }


    @Test
    void totalSizeWorksOnValidStructures(){
        Structure structureGare = new Structure(Structure.field(0, Structure.FieldType.U16),
                                                    Structure.field(1, Structure.FieldType.S32),
                                                    Structure.field(2, Structure.FieldType.S32));

        Structure structureNomAlternatif = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U16));

        Structure structureVoies = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U16));

        assertEquals(10, structureGare.totalSize());
        assertEquals(4, structureNomAlternatif.totalSize());
        assertEquals(4, structureVoies.totalSize());


    }

    @Test
    void offsetWorksOnValidStructures(){
        int ALIAS_ID = 0;
        int STATION_NAME_ID = 1;

        Structure STRUCTURE = new Structure(
                Structure.field(ALIAS_ID, Structure.FieldType.U16),
                Structure.field(STATION_NAME_ID, Structure.FieldType.U16));

        int offset = STRUCTURE.offset(STATION_NAME_ID, 1);


        assertEquals(6, offset);

    }





}
