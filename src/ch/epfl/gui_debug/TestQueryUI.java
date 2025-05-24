package ch.epfl.gui_debug;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.gui.DetailUI;
import ch.epfl.rechor.gui.QueryUI;
import ch.epfl.rechor.gui.StopField;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyExtractor;
import ch.epfl.rechor.journey.Profile;
import ch.epfl.rechor.journey.Router;
import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;

public final class TestQueryUI extends Application {
    public static void main(String[] args) { launch(args); }

    static int stationId(Stations stations, String stationName) {
        for (var i = 0; i < stations.size(); i += 1)
            if (stations.name(i).equals(stationName)) return i;
        throw new NoSuchElementException();
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        StopIndex stopIndex = new StopIndex(allNames(), alternateNamesMap());
        QueryUI queryUI = QueryUI.create(stopIndex);
        Pane root = new BorderPane(queryUI.rootNode());


        primaryStage.setScene(new Scene(root));
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(600);
        primaryStage.show();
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
