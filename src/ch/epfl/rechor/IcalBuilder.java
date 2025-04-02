package ch.epfl.rechor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * Constructs a calendar event builder with no characters in it
 */
public final class IcalBuilder {
    private StringBuilder sb = new StringBuilder();
    private List<Component> activeComponents = new ArrayList<>();;
    public enum Component {
        VCALENDAR,
        VEVENT;
    }
    public enum Name {
        BEGIN,
        END,
        PRODID,
        VERSION,
        UID,
        DTSTAMP,
        DTSTART,
        DTEND,
        SUMMARY,
        DESCRIPTION;
    }

    /**
     *
     * @param text the text to be formatted
     * @return the same text but with a CRLF and a space after every 75 characters
     */
    private String formatICalText(String text){
        StringBuilder sb = new StringBuilder();
        if (text.length() > 75){
            return sb.append(text, 0, 75).append("\r\n").append(formatICalText(" "+text.substring(75))).toString();
        } else {
            return sb.append(text).append("\r\n").toString();
        }
    }

    /**
     * adds a line to the current Component in construction with the specified {@code Name} and {@code Value}
     * @param name the name of the event
     * @param value the value attached to the event
     * @return this builder for method chaining
     */
    public IcalBuilder add(Name name, String value){
        sb.append(formatICalText(name.name()+":"+value));
        return this;
    }

    /**
     * adds a line to the current Component in construction with the specified {@code Name} and {@code dateTime}
     * @param name the name of the event
     * @param dateTime the dateTime attached to the event
     * @return this builder for method chaining
     */
    public IcalBuilder add(Name name, LocalDateTime dateTime){

        String month = (dateTime.getMonthValue() < 10) ? "0"+dateTime.getMonthValue() : ""+dateTime.getMonthValue();
        String day = (dateTime.getDayOfMonth() < 10) ? "0"+dateTime.getDayOfMonth():""+dateTime.getDayOfMonth();
        String hour = (dateTime.getHour() < 10) ? "0"+dateTime.getHour() :""+dateTime.getHour();
        String minute = (dateTime.getMinute() < 10) ? "0"+dateTime.getMinute() : ""+dateTime.getMinute();
        String second = (dateTime.getSecond() < 10) ? "0"+dateTime.getSecond() : ""+dateTime.getSecond();

        sb.append(formatICalText(name.name()+":"+dateTime.getYear()+month+day+"T"+hour+minute+second));
        return this;
    }

    /**
     * begins the specified component
     * @param component the component to Begin
     * @return this builder for method chaining
     */
    public IcalBuilder begin(Component component){
        sb.append(formatICalText(Name.BEGIN.name()+":"+component.name()));
        activeComponents.add(component);
        return this;
    }

    /**
     * ends the currently active component
     * @return this builder for method chaining
     */
    public IcalBuilder end(){
        Preconditions.checkArgument(!activeComponents.isEmpty());
        sb.append(formatICalText(Name.END.name()+":"+activeComponents.getLast().name()));
        activeComponents.removeLast();
        return this;
    }

    /**
     * Builds the ICalendar in construction
     * @return a valid ICalendar formatted String
     */
    public String build(){
        Preconditions.checkArgument(activeComponents.isEmpty());
        return sb.toString();
    }






}
