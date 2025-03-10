package ch.epfl.rechor.timetable.mapped;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.*;
import java.nio.channels.FileChannel;

import static org.junit.jupiter.api.Assertions.*;

public class MyStructuredBuffer {
    @Test
    void strcutureBufferThrowsIllegalArgumentException() throws IOException {


        Structure s = new Structure(new Structure.Field(0, Structure.FieldType.U8),
                new Structure.Field(1, Structure.FieldType.U16));
        //total size  = 8 + 16 = 24

        MappedByteBuffer buffer = new RandomAccessFile("data.bin", "rw").getChannel().map(FileChannel.MapMode.READ_WRITE, 0, 17);
        assertThrows(IllegalArgumentException.class, () -> {
            new StructuredBuffer(s, buffer);
        });

        MappedByteBuffer buffer2 = new RandomAccessFile("data.bin", "rw").getChannel().map(FileChannel.MapMode.READ_WRITE, 0, 25);
        assertThrows(IllegalArgumentException.class, () -> {
            new StructuredBuffer(s, buffer2);
        });

    }



    @Test
    void sizeWorks(){
        ByteBuffer buffer = ByteBuffer.allocate(12);

        buffer.put(new byte[]{
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x01, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x01
        });

        buffer.flip();

        Structure structureVoies = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U16));

        StructuredBuffer sb = new StructuredBuffer(structureVoies, buffer);

        assertEquals(3, sb.size());
    }

    @Test
    void getU8Works(){
        ByteBuffer buffer = ByteBuffer.allocate(8);

        buffer.put(new byte[]{
                0x00, 0x05,
                0x00, 0x04,
                0x00, 0x02,
                0x00, 0x03
        });

        buffer.flip();

        Structure s = new Structure(Structure.field(0, Structure.FieldType.U8),
                Structure.field(1, Structure.FieldType.U8));

        StructuredBuffer sb = new StructuredBuffer(s, buffer);

        for (int i = 0; i < sb.size(); i++){
            for (int j = 0; j < s.totalSize(); j++){
                assertEquals(buffer.get(j+i*s.totalSize()), sb.getU8(j,i));
            }
        }

    }


    @Test
    void getU16Works(){
        ByteBuffer buffer = ByteBuffer.allocate(8);

        buffer.put(new byte[]{
                0x00, 0x05, 0x00, 0x04,
                0x00, 0x02, 0x00, 0x03
        });

        buffer.flip();

        Structure s = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.U16));

        StructuredBuffer sb = new StructuredBuffer(s, buffer);

        assertEquals(5, sb.getU16(0,0));
        assertEquals(4, sb.getU16(1,0));
        assertEquals(2, sb.getU16(0,1));
        assertEquals(3, sb.getU16(1,1));

    }


    @Test
    void getS32Works(){
        ByteBuffer buffer = ByteBuffer.allocate(20); // 20 bytes

        buffer.put(new byte[]{
                0x00, 0x04,      0x04, (byte) 0xB6, (byte) 0xCA, 0x14,     0x21, 0x14, 0x1F, (byte) 0xA1,
                0x00, 0x06,      0x04, (byte) 0xDC, (byte) 0xCC, 0x12,     0x21, 0x18, (byte) 0xDA, 0x03
        });


        buffer.flip();

        Structure s = new Structure(Structure.field(0, Structure.FieldType.U16),
                Structure.field(1, Structure.FieldType.S32),
                Structure.field(2, Structure.FieldType.S32));

        StructuredBuffer sb = new StructuredBuffer(s, buffer);

        assertEquals(79088148, sb.getS32(1,0) );
        assertEquals(554966945, sb.getS32(2,0));
        assertEquals(81579026, sb.getS32(1,1));
        assertEquals(555276803, sb.getS32(2,1));

    }

}
