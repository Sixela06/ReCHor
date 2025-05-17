package ch.epfl.gui_debug;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.gui.StopField;

import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;

import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

public class TestStopField extends Application {
    public static void main(String[] args) { launch(args); }

    static int stationId(Stations stations, String stationName) {
        for (var i = 0; i < stations.size(); i += 1)
            if (stations.name(i).equals(stationName)) return i;
        throw new NoSuchElementException();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        StopIndex stopIndex = new StopIndex(allNames(), alternateNamesMap());
        StopField stopField = StopField.create(stopIndex);
        TextField textField = stopField.textField();


        Button button = new Button("button");


        BorderPane root = new BorderPane();
        root.setTop(textField);
        root.setBottom(button);

        primaryStage.setScene(new Scene(root));
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(600);
//        primaryStage.setTitle("Rechor");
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
