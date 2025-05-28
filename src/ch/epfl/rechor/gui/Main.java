package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyExtractor;
import ch.epfl.rechor.journey.Profile;
import ch.epfl.rechor.journey.Router;
import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

public class Main extends Application {
    public static final int SCREEN_MIN_WIDTH = 800;
    public static final int SCREEN_MIN_HEIGHT = 600;
    public static final String TITLE = "ReCHor";
    public static final String TIMETABLE_FILE = "timetable";
    private Profile cachedProfile = null;
    private ObservableValue<List<Journey>> allJourneysObservable;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            TimeTable timeTable = new CachedTimeTable(
                    FileTimeTable.in(Path.of(TIMETABLE_FILE)));
            StopIndex stopIndex = new StopIndex(allNames(timeTable), alternateNamesMap(timeTable));
            Stations stations = timeTable.stations();
            Router router = new Router(timeTable);
            BorderPane root = new BorderPane();
            Scene scene = new Scene(root);
            SplitPane splitPane = new SplitPane();
            QueryUI queryUI = QueryUI.create(stopIndex);


            //Extract the journey when the profile, or the departure stop is changed
            allJourneysObservable = Bindings.createObjectBinding(() -> {
                String depStation = queryUI.depStopO().getValue();
                String arrStation = queryUI.arrStopO().getValue();
                LocalDate date = queryUI.dateO().getValue();

                if (arrStation != null && !arrStation.isEmpty() && date != null) {
                    int arrStationId = stationId(stations, arrStation);
                    Profile profile = getOrUpdateProfile(router, date, arrStationId);
                    if (depStation != null && !depStation.isEmpty()) {
                        return JourneyExtractor.journeys(profile, stationId(stations, depStation));
                    }
                }
                return null;
            }, queryUI.arrStopO(), queryUI.dateO(), queryUI.depStopO());

            //Update the splitPane containing the SummaryUI object and the DetailUI object
            allJourneysObservable.subscribe(journeys -> {
                splitPane.getItems().clear();
                SummaryUI summaryUI = null;
                DetailUI detailUI;
                if (journeys != null) {
                    summaryUI = SummaryUI.create(new SimpleObjectProperty<>(journeys),
                                                queryUI.timeO());
                }
                ObservableValue<Journey> selectedJourney = summaryUI == null ?
                                    new SimpleObjectProperty<>(null) :
                                    summaryUI.selectedJourneyO();

                detailUI = DetailUI.create(selectedJourney);
                splitPane.getItems().addAll(summaryUI == null ? new VBox() : summaryUI.rootNode(),
                                            detailUI.rootNode());
            });


            root.setTop(queryUI.rootNode());
            root.setCenter(splitPane);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(SCREEN_MIN_WIDTH);
            primaryStage.setMinHeight(SCREEN_MIN_HEIGHT);
            primaryStage.setTitle(TITLE);
            primaryStage.show();
            Platform.runLater(() -> scene.lookup("#depStop").requestFocus());

        } catch (IOException e) {
            System.err.println(e + "Failed to load timetable");
        }
    }

    /**
     * Updates or initializes the cached profile if its parameters do not match with the provided
     * ones.
     * @param router the router
     * @param date the new date
     * @param arrStationId the new arrival station id
     * @return a profile corresponding to the given parameters
     */
    private Profile getOrUpdateProfile(Router router, LocalDate date, int arrStationId) {
        int cachedArrStationId;
        LocalDate cachedDate;
        if (cachedProfile == null) {
            cachedProfile = router.profile(date, arrStationId);;
        } else {
            cachedArrStationId = cachedProfile.arrStationId();
            cachedDate = cachedProfile.date();
            if (!cachedDate.equals(date) || cachedArrStationId != arrStationId){
                cachedProfile = router.profile(date, arrStationId);
            }
        }
        return cachedProfile;
    }

    /**
     * Gets the id of the station in the timetable
     * @param stations the stations corresponding to the timetable
     * @param stationName the requested station to search
     * @return the id of the stationName
     */
    private static int stationId(Stations stations, String stationName) {
        for (var i = 0; i < stations.size(); i += 1)
            if (stations.name(i).equals(stationName)) return i;
        throw new NoSuchElementException();
    }

    /**
     * Creates a String to String map containing all the alternate names of the stations registered
     * in the timetable, associates it to the default name of the station (ex. Losanna is mapped to
     * Lausanne)
     * @param timeTable the timetable containing all the stations
     * @return a String to String mapping of all the aliases to the corresponding default station
     * name.
     */
    private static Map<String, String> alternateNamesMap(TimeTable timeTable) {
        Map<String, String> alternateNamesMap = new HashMap<>();
        for (int i = 0; i < timeTable.stationAliases().size(); i++) {
            alternateNamesMap.put(timeTable.stationAliases().alias(i),
                    timeTable.stationAliases().stationName(i));
        }
        return alternateNamesMap;
    }

    /**
     * Creates a List of Strings containing all station names in the timetable
     * @param timeTable the timetable containing all the station names
     * @return the List of String with all the station names
     */
    private static List<String> allNames(TimeTable timeTable) {
        List<String> allNames = new ArrayList<>();
        for (int i = 0; i < timeTable.stations().size(); i++) {
            allNames.add(timeTable.stations().name(i));
        }
        return allNames;
    }
}

