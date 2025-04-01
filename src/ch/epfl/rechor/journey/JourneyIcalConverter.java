package ch.epfl.rechor.journey;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.IcalBuilder;

import java.time.LocalDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public abstract class JourneyIcalConverter {

    /**
     * Converts a journey to a standardized format of iCalendar
     * @param journey the journey to be converted to an Icalendar Event
     * @return the journey formatted to an iCalendar {@code String}
     */
    public static String toIcalendar(Journey journey){

        StringJoiner descriptionContent = new StringJoiner("\\n");

        for (Journey.Leg leg : journey.legs()){
            switch (leg) {
                case Journey.Leg.Foot f -> descriptionContent.add(FormatterFr.formatLeg(f));
                case Journey.Leg.Transport t -> descriptionContent.add(FormatterFr.formatLeg(t));
            }
        }

        return new IcalBuilder().begin(IcalBuilder.Component.VCALENDAR)
                .add(IcalBuilder.Name.VERSION, "2.0")
                .add(IcalBuilder.Name.PRODID, "ReCHor")
                .begin(IcalBuilder.Component.VEVENT)
                .add(IcalBuilder.Name.UID, UUID.randomUUID().toString())
                .add(IcalBuilder.Name.DTSTAMP, LocalDateTime.now())
                .add(IcalBuilder.Name.DTSTART, journey.depTime())
                .add(IcalBuilder.Name.DTEND, journey.arrTime())
                .add(IcalBuilder.Name.SUMMARY, journey.depStop().name() + " → " + journey.arrStop().name())
                .add(IcalBuilder.Name.DESCRIPTION, descriptionContent.toString())
                .end()
                .end()
                .build();
    }
}
