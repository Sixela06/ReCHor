package ch.epfl.rechor.gui;
import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.Json;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import ch.epfl.rechor.journey.Vehicle;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.FileChooser;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates a detailed view of a journey
 * @param rootNode of the component
 */
public record DetailUI(Node rootNode) {
    private static final int CIRCLE_RADIUS = 4;
    private static final int ICON_SIZE = 31;

    /**
     * Creates a detailed view of the selected Journey that is updated when the observed journey
     * changes.
     * @param journey an observable journey
     * @return a DetailUI of the corresponding journey
     */
    public static DetailUI create(ObservableValue<Journey> journey) {
        //initialise all components;
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToHeight(true);
        scrollPane.setFitToWidth(true);
        scrollPane.getStylesheets().add("detail.css");

        Scene scene = new Scene(scrollPane);
        StackPane stackPane1 = new StackPane();

        VBox noJourney = new VBox();
        noJourney.setId("no-journey");

        VBox journeyBox = new VBox();

        StackPane journeyStack = new StackPane();

        Pane annotationPane = new Pane();
        annotationPane.setId("annotations");

        Map<Circle, Circle> circlePairs = new HashMap<>();
        GridPane legGrid = new GridPane() {
            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                annotationPane.getChildren().clear();
                for (Circle depCircle : circlePairs.keySet()) {
                    Circle arrCircle = circlePairs.get(depCircle);
                    Line line = new Line();

                    line.setStartX(depCircle.getBoundsInParent().getCenterX());
                    line.setStartY(depCircle.getBoundsInParent().getCenterY());
                    line.setEndX(arrCircle.getBoundsInParent().getCenterX());
                    line.setEndY(arrCircle.getBoundsInParent().getCenterY());
                    line.setStrokeWidth(2);
                    line.setStroke(Color.RED);

                    annotationPane.getChildren().addAll(line);

                }

            }
        };
        legGrid.setId("legs");

        HBox buttonsBox = new HBox();
        buttonsBox.setId("buttons");

        Label noJourneyTxt = new Label("Aucun Voyage");
        noJourney.getChildren().add(noJourneyTxt);


        //update the components corresponding to the journey
        journey.subscribe(j -> {

            if (j!=null) {
                noJourney.setVisible(false);
                journeyBox.setVisible(true);
                displayDetailJourney(annotationPane ,legGrid, journey.getValue(), circlePairs);
                displayButtons(scene, buttonsBox, journey.getValue());
            }
            else {
                noJourney.setVisible(true);
                journeyBox.setVisible(false);
            }
        });

        journeyBox.getChildren().addAll(journeyStack, buttonsBox);
        journeyStack.getChildren().addAll(annotationPane, legGrid);
        stackPane1.getChildren().addAll(journeyBox, noJourney);
        scrollPane.setContent(stackPane1);

        return new DetailUI(scene.getRoot());

    }


    /**
     * Adds the corresponding "legs" GridPane and "annotations" Pane to the scene graph
     * @param annotationPane the Pane containing the annotations
     * @param legGrid the grid containing the journey details
     * @param journey the journey to display
     * @param circlePairs the map of circles to join in the annotationPane
     */
    private static void displayDetailJourney(Pane annotationPane,GridPane legGrid,
                                             Journey journey, Map<Circle,Circle> circlePairs) {

        int row = 0;
        legGrid.getChildren().clear();
        annotationPane.getChildren().clear();
        circlePairs.clear();

        for (Journey.Leg leg: journey.legs()){
            if (leg instanceof Journey.Leg.Transport transportLeg){
                Label depTime = new Label(FormatterFr.formatTime(leg.depTime()));
                Label depStation = new Label(leg.depStop().name());
                Label depPlatform = new Label(FormatterFr.formatPlatformName(leg.depStop()));
                Label arrTime = new Label(FormatterFr.formatTime(leg.arrTime()));
                Label arrStation = new Label(leg.arrStop().name());
                Label arrPlatform = new Label(FormatterFr.formatPlatformName(leg.arrStop()));
                Label destination = new Label(FormatterFr.formatRouteDestination(transportLeg));
                Vehicle currentVehicle = transportLeg.vehicle();
                ImageView vehicleIcon = new ImageView(VehicleIcons.iconFor(currentVehicle));
                VBox dropdownBox = new VBox();
                Circle depCircle = new Circle(CIRCLE_RADIUS);
                Circle arrCircle = new Circle(CIRCLE_RADIUS);

                circlePairs.put(depCircle, arrCircle);
                GridPane.setValignment(vehicleIcon, VPos.TOP);
                vehicleIcon.setFitHeight(ICON_SIZE);
                vehicleIcon.setFitWidth(ICON_SIZE);
                depTime.getStyleClass().add("departure");
                depPlatform.getStyleClass().add("departure");


                dropdownBox.getChildren().add(destination);
                // create the DropDown menu (Accordion) with the intermediate steps
                if (!transportLeg.intermediateStops().isEmpty()){
                    List<Journey.Leg.IntermediateStop> intermediateStops = transportLeg.intermediateStops();
                    int numberOfStops = intermediateStops.size();
                    Duration duration = transportLeg.duration();
                    VBox intermediateBox = new VBox();
                    for (Journey.Leg.IntermediateStop intermediateStop: intermediateStops){
                        Label formattedIntermediateStop = new Label(
                                FormatterFr.formatTime(intermediateStop.arrTime()) + " " +
                                        FormatterFr.formatTime(intermediateStop.depTime()) + " " +
                                        intermediateStop.stop().name());

                        intermediateBox.getChildren().addLast(formattedIntermediateStop);
                    }
                    String title = numberOfStops + (numberOfStops == 1 ? " arrêt, " : " arrêts, ")
                            + FormatterFr.formatDuration(duration);
                    TitledPane t = new TitledPane(title, intermediateBox);
                    Accordion accordion = new Accordion();
                    accordion.getPanes().addAll(t);
                    dropdownBox.setAlignment(Pos.TOP_LEFT);
                    dropdownBox.getChildren().addAll(accordion);
                    GridPane.setColumnSpan(dropdownBox, 2);
                    GridPane.setValignment(destination, VPos.TOP);
                }

                // Add the elements to the gridPane
                legGrid.addRow(row++, depTime, depCircle,depStation,depPlatform);
                legGrid.add(vehicleIcon, 0, row);
                legGrid.add(dropdownBox, 2, row++);
                legGrid.addRow(row++, arrTime,arrCircle,arrStation,arrPlatform);
            }
            else if (leg instanceof Journey.Leg.Foot footLeg){
                Label footStep = new Label(FormatterFr.formatLeg(footLeg));
                legGrid.add(footStep, 2, row++);
                GridPane.setColumnSpan(footStep, 2);
            }

        }

    }

    /**
     * Adds the buttons to the scene graph
     * @param scene the scene
     * @param buttonsBox the button's parent
     * @param journey the journey
     */
    private static void displayButtons(Scene scene,  HBox buttonsBox ,Journey journey){
        buttonsBox.getChildren().clear();
        Button mapButton = new Button("Carte");
        Button calendarButton = new Button("Calendrier");
        mapButton.setOnAction( e-> openMapOnBrowser(journey));
        calendarButton.setOnAction(e-> exportCalendar(scene, journey));
        buttonsBox.getChildren().addAll(mapButton, calendarButton);
    }


    /**
     * Opens a map of the journey on the browser
     * @param journey the journey
     */
    private static void openMapOnBrowser(Journey journey) {
        try {
            Json.JObject jsonJourney = JourneyGeoJsonConverter.toGeoJson(journey);
            URI url = new URI(
                    "https",
                    "umap.osm.ch",
                    "/fr/map",
                    "data="+jsonJourney,
                    null);

            Desktop.getDesktop().browse(url);
        }
        catch (URISyntaxException | IOException e) {
            System.err.println(e.getMessage());
        }

    }

    /**
     * Opens a file dialog to export the iCalendar file corresponding to the journey
     * @param scene the scene
     * @param journey the journey
     */
    private static void exportCalendar(Scene scene, Journey journey) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Journey");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        fileChooser.setInitialFileName(journey.depStop().name() + "-" + journey.arrStop().name());
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("ICalendar Files", "*.ical"),
                new FileChooser.ExtensionFilter("Text Files",  "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*"));

        File selectedFile = fileChooser.showSaveDialog(scene.getWindow());
        if (selectedFile != null) {
            Path selectedPath = Path.of(selectedFile.getAbsolutePath());
            try{
                Files.writeString(selectedPath, JourneyIcalConverter.toIcalendar(journey));
            }
            catch (IOException e){
                System.err.println(e.getMessage());
            }

        }
    }
}
