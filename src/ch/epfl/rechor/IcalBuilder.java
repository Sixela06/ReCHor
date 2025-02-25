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
        sb.append(formatICalText(name.name()+":"+dateTime.getYear()+dateTime.getMonthValue()+dateTime.getDayOfMonth()+"T"+dateTime.getHour()+":"+dateTime.getMinute()+":"+dateTime.getHour()+dateTime.getMinute()+dateTime.getSecond()));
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
