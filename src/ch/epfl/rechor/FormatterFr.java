package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import javax.xml.datatype.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

public final class FormatterFr {
    public static String formatDuration(Duration duration){
        if (duration.getHours() == 0){
            return duration.getMinutes() + " min";
        }
        else{
            return duration.getHours() + " h " + duration.getMinutes() + " min";
        }
    }
    public static String formatTime(LocalDateTime dateTime){
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendValue(ChronoField.DAY_OF_MONTH)
                .appendLiteral('/')
                .appendValue(ChronoField.MONTH_OF_YEAR)
                .appendLiteral('/')
                .appendValue(ChronoField.YEAR)
                .toFormatter();
        return  fmt.format(LocalDate.of(2025, Month.FEBRUARY, 18)) + "/" +dateTime.getHour() +"h" + dateTime.getMinute() + "min";
    }
    public static String formatPlatformName(Stop stop){
        if (stop.platformName().isEmpty()){
            return "";
        }
        else{
            if (stop.platformName().startsWith("0")||stop.platformName().startsWith("1")||stop.platformName().startsWith("2")||stop.platformName().startsWith("3")||stop.platformName().startsWith("4")||stop.platformName().startsWith("5")||stop.platformName().startsWith("6")||stop.platformName().startsWith("7")||stop.platformName().startsWith("8")||stop.platformName().startsWith("9")){
                return " voie " + stop.platformName();
            }else{
                return " quai "+stop.platformName();
            }
        }
    }

    public static String formatLeg(Journey.Leg.Foot footLeg){
        if (footLeg.isTransfer()){
            return "changement ("+footLeg.duration()+")";
        }else{
            return "trajet à pied ("+footLeg.duration()+")";
        }
    }

    public static String formatLeg(Journey.Leg.Transport leg){
        if(!leg.depStop().platformName().isEmpty()){
            return leg.depTime() +" "+ leg.depStop().name() + " ("+leg.depStop().platformName()+") → " + leg.arrStop().name() + " (arr. "+ leg.arrTime() + " "+ leg.arrStop().platformName()+")";
        }else{
            return leg.depTime() +" "+ leg.depStop().name() + " → " + leg.arrStop().name() + " (arr. "+ leg.arrTime() + " "+ leg.arrStop().platformName()+")";

            }
        }
    public static String formatRouteDestination(Journey.Leg.Transport transportLeg){
        return transportLeg.route()+" Destination " +transportLeg.destination();
    }



}

