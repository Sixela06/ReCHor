package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

/**
 * this class (it can't create an instance) gives methodes that help represents textual informations (timess, directions, routes, names, ...)
 */
public final class FormatterFr {
    /**
     * this method receives a duration in minutes represented by a a Duration type.
     * @param duration represents a duration in minutes.
     * @return returns a textual representation of the duration ([hour] h [minutes] min)
     */
    public static String formatDuration(Duration duration){
        if (duration.toHours() == 0){
            return duration.toMinutes() + " min";
        }
        else{
            return duration.toHours() + " h " + duration.toMinutesPart() + " min";
        }
    }

    /**
     * this method gives a textual representation of a time and date.
     * @param dateTime represents the time and date given by a LocalDateTime type.
     * @return returns the textual representation of time and date given ([day of month]/[month]/[year]/[hour]h[mintues])
     */
    public static String formatTime(LocalDateTime dateTime){
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendValue(ChronoField.DAY_OF_MONTH)
                .appendLiteral('/')
                .appendValue(ChronoField.MONTH_OF_YEAR)
                .appendLiteral('/')
                .appendValue(ChronoField.YEAR)
                .toFormatter();
        if (dateTime.getMinute() < 10){
            return dateTime.getHour() +"h0" + dateTime.getMinute();
        }else{
            return dateTime.getHour() +"h" + dateTime.getMinute();
        }

    }

    /**
     * this method gives the textual representation platforms of a given stop, if it doesn't have one it returns null.
     * @param stop represents the stop we want to get the platform name from
     * @return returns the textual representation of the platform name (voie [name of voie] or quai [name of quai])
     */
    public static String formatPlatformName(Stop stop){
        if (stop.platformName() == null ||stop.platformName().equals("")){
            return "";
        }
        else{
            if (stop.platformName().startsWith("0")||stop.platformName().startsWith("1")||stop.platformName().startsWith("2")||stop.platformName().startsWith("3")||stop.platformName().startsWith("4")||stop.platformName().startsWith("5")||stop.platformName().startsWith("6")||stop.platformName().startsWith("7")||stop.platformName().startsWith("8")||stop.platformName().startsWith("9")){
                return "voie " + stop.platformName();
            }else{
                return "quai " + stop.platformName();
            }
        }
    }

    /**
     * this method gives the textual representation of the steps by foot or transfers.
     * @param footLeg represents the step by foot or transfer (Journey.Leg.Foot type)
     * @return returns the textual representation of the footleg (changement ([minutes] min) or trajet à pied ([minutes] min))
     */
    public static String formatLeg(Journey.Leg.Foot footLeg){
        if (footLeg.isTransfer()){
            return "changement (" + formatDuration(footLeg.duration()) + ")";
        }else{
            return "trajet à pied (" + formatDuration(footLeg.duration()) + ")";
        }
    }

    /**
     * this method gives the textual representation of all transport information in a step (deptime, platform, name,...)
     * @param leg represents the leg of a given transport with all the needed information (Journey.Leg.Transport type)
     * @return returns the textual representation fo the transport ([departure time] [name of the train station] ([name of the platforms if it has one. if it doesn't, no parenthesis]) -> [name of the arrival train station] (arr. [arrival time] [name of the platform if it has one]))
     */
    public static String formatLeg(Journey.Leg.Transport leg){
        if(leg.depStop().platformName() != null){
            if(leg.arrStop().platformName()!=null) {
                return formatTime(leg.depTime()) + " " + leg.depStop().name() + " (voie " + leg.depStop().platformName() + ") → " + leg.arrStop().name() + " (arr. " + formatTime(leg.arrTime()) + " voie " + leg.arrStop().platformName() + ")";
            }else{
                return formatTime(leg.depTime()) + " " + leg.depStop().name() + " (voie " + leg.depStop().platformName() + ") → " + leg.arrStop().name() + " (arr. " + formatTime(leg.arrTime()) + ")";
            }
        }else{
            if(leg.arrStop().platformName()!=null) {
                return formatTime(leg.depTime()) + " " + leg.depStop().name() + " → " + leg.arrStop().name() + " (arr. " + formatTime(leg.arrTime()) + " voie " + leg.arrStop().platformName() + ")";
            }else{
                return formatTime(leg.depTime()) + " " + leg.depStop().name() + " → " + leg.arrStop().name() + " (arr. " + formatTime(leg.arrTime()) + ")";
            }
        }
    }

    /**
     * this method gives the textual representation of the route and direction in which a given transport is in.
     * @param transportLeg represents the transport we are interested in.
     * @return returns the textual representation of the transport ([name of the route] direction [direction])
     */
    public static String formatRouteDestination(Journey.Leg.Transport transportLeg){
        return transportLeg.route()+" Direction " +transportLeg.destination();
    }



}

