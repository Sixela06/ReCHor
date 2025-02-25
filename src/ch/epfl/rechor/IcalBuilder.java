package ch.epfl.rechor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    private String formatICalText(String text){
        StringBuilder sb = new StringBuilder();
        if (text.length() > 75){
            return sb.append(text, 0, 75).append("\r\n").append(formatICalText(" "+text.substring(75))).toString();
        } else {
            return sb.append(text).append("\r\n").toString();
        }
    }

    public IcalBuilder add(Name name, String value){
        sb.append(formatICalText(name.name()+":"+value));
        return this;
    }

    public IcalBuilder add(Name name, LocalDateTime dateTime){
        String month = ""+dateTime.getMonthValue();
        String day = ""+dateTime.getDayOfMonth();
        String hour = ""+dateTime.getHour();
        String minute = ""+dateTime.getMinute();
        String second = ""+dateTime.getSecond();
        if (dateTime.getMonthValue() < 10){
            month = "0"+dateTime.getMonthValue();
        }
        if (dateTime.getDayOfMonth() < 10){
            day = "0"+dateTime.getDayOfMonth();
        }
        if (dateTime.getHour() < 10){
            hour = "0"+dateTime.getHour();
        }
        if (dateTime.getMinute() < 10){
            minute = "0"+dateTime.getMinute();
        }
        if (dateTime.getSecond() < 10){
            second = "0"+dateTime.getSecond();
        }
        sb.append(formatICalText(name.name()+":"+dateTime.getYear()+month+day+"T"+hour+minute+second));
        return this;
    }

    public IcalBuilder begin(Component component){
        sb.append(formatICalText(Name.BEGIN.name()+":"+component.name()));
        activeComponents.add(component);
        return this;
    }

    public IcalBuilder end(){
        Preconditions.checkArgument(!activeComponents.isEmpty());
        sb.append(formatICalText(Name.END.name()+":"+activeComponents.getLast().name()));
        activeComponents.removeLast();
        return this;
    }

    public String build(){
        Preconditions.checkArgument(activeComponents.isEmpty());
        return sb.toString();
    }






}
