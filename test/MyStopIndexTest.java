import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MyStopIndexTest {



    public static void main(String[] args) throws IOException {

        StopIndex stopIndex = new StopIndex(allNames(), alternateNamesMap());
        stopIndex.stopsMatching("gare", 5).forEach(System.out::println);

    }

    private static Map<String, String> alternateNamesMap() throws IOException {
        TimeTable timeTable = FileTimeTable.in(Path.of("timetable"));
        Map<String, String> alternateNamesMap = new HashMap<>();
        for (int i = 0; i < timeTable.stationAliases().size(); i++){
            alternateNamesMap.put(timeTable.stationAliases().alias(i), timeTable.stationAliases().stationName(i) );
        }
        return alternateNamesMap;
    }

    private static List<String> allNames() throws IOException {
        List<String> allNames = new ArrayList<>();
        TimeTable timeTable = FileTimeTable.in(Path.of("timetable"));
        for (int i = 0; i < timeTable.stations().size(); i++){
            allNames.add(timeTable.stations().name(i));
        }
        return allNames;
    }


}
