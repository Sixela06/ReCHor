package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.Month;
import static org.junit.jupiter.api.Assertions.*;


class MyIcalBuilderTest {
    @Test
    void IcalBuilderAddWorks() {
        assertEquals("VERSION:2.0"+"\r\n", new IcalBuilder().add(IcalBuilder.Name.VERSION, "2.0").build());
        assertEquals("UID:bbff399f-d276-4052-8798-9c2f227353de"+"\r\n", new IcalBuilder().add(IcalBuilder.Name.UID, "bbff399f-d276-4052-8798-9c2f227353de").build());
        assertEquals("PRODID:"+"\r\n", new IcalBuilder().add(IcalBuilder.Name.PRODID, "").build() );

        var d = LocalDateTime.of(2025, Month.FEBRUARY, 16, 18,27, 50);
        assertEquals("DTSTAMP:20250216T182750"+"\r\n", new IcalBuilder().add(IcalBuilder.Name.DTSTAMP, d).build());
        var d2 = LocalDateTime.of(1111, Month.NOVEMBER, 11, 11,11, 11);
        assertEquals("DTSTART:11111111T111111"+"\r\n", new IcalBuilder().add(IcalBuilder.Name.DTSTART, d2).build());
    }

    @Test
    void IcalBuilderBeginEndWorks() {
        IcalBuilder c1 = new IcalBuilder().begin(IcalBuilder.Component.VCALENDAR);
        IcalBuilder c2 = new IcalBuilder().begin(IcalBuilder.Component.VCALENDAR).begin(IcalBuilder.Component.VEVENT);
        IcalBuilder c3 = new IcalBuilder().begin(IcalBuilder.Component.VEVENT);


        assertThrows(IllegalArgumentException.class, () -> {c1.build(); });
        assertThrows(IllegalArgumentException.class, () -> {c2.build(); });
        assertThrows(IllegalArgumentException.class, () -> {c3.build(); });


        c1.end().begin(IcalBuilder.Component.VEVENT);
        c2.end();
        c3.begin(IcalBuilder.Component.VCALENDAR);

        assertThrows(IllegalArgumentException.class, () -> {c1.build(); });
        assertThrows(IllegalArgumentException.class, () -> {c2.build(); });
        assertThrows(IllegalArgumentException.class, () -> {c3.build(); });

        c1.end();
        c2.end();
        c3.end().end();

        assertEquals("BEGIN:VCALENDAR"+"\r\n"+"END:VCALENDAR"+"\r\n"+"BEGIN:VEVENT"+"\r\n"+"END:VEVENT"+"\r\n", c1.build());
        assertEquals("BEGIN:VCALENDAR"+"\r\n"+"BEGIN:VEVENT"+"\r\n"+"END:VEVENT"+"\r\n"+"END:VCALENDAR"+"\r\n", c2.build());
        assertEquals("BEGIN:VEVENT"+"\r\n"+"BEGIN:VCALENDAR"+"\r\n"+"END:VCALENDAR"+"\r\n"+"END:VEVENT"+"\r\n", c3.build());



        IcalBuilder c4 = new IcalBuilder();
        assertThrows(IllegalArgumentException.class, () -> {c4.end(); });
    }


}
