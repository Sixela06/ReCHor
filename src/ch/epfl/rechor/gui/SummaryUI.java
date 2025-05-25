package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Cell;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.chrono.ChronoLocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {
    public static SummaryUI create(ObservableValue<List<Journey>> journeys, ObservableValue<LocalTime> time){
        ListView<Journey> listView = new ListView<>();
        listView.getStylesheets().add("summary.css");
        journeys.subscribe((oV)->{
            System.out.println("pass");
            ObservableList<Journey> journeysO = FXCollections.observableList(journeys.getValue());
            listView.setItems(journeysO);
            listView.setCellFactory(lv -> new JourneyCell());


        });

        time.subscribe(t -> {
            journeySelection(listView, time.getValue());
        });







        return new SummaryUI(listView,listView.getSelectionModel().selectedItemProperty());
    }

    public static void journeySelection(ListView<Journey> listView,LocalTime time){

        Journey selectedJourney = null;
        for (Journey j : listView.getItems()){
            LocalTime depTime = j.depTime().toLocalTime();
            if (!depTime.isBefore(time)){
                selectedJourney = j;
                break;
            }
        }

        if (selectedJourney != null){
            listView.getSelectionModel().select(selectedJourney);
            listView.scrollTo(listView.getSelectionModel().getSelectedIndex());
        }

    }
    


    private static class JourneyCell extends ListCell<Journey> {
        private final BorderPane borderPane=new BorderPane();
        private final HBox routeHBox = new HBox();
        private final ImageView imageView  = new ImageView();
        private final Text directionTxt = new Text();
        private final Text departureTxt = new Text();
        private final Text arrivalTxt = new Text();
        private final Line line = new Line();
        private final List<Circle> circles = new ArrayList<>();
        private final HBox durationHBox = new HBox();
        private final Text durationTxt = new Text();
        private Pane pane = new Pane();
        private final Circle firstCircle = new Circle();
        private final Circle lastCircle = new Circle();

        public JourneyCell(){
            borderPane.setLeft(departureTxt);
            borderPane.setRight(arrivalTxt);
            borderPane.setBottom(durationHBox);
            durationHBox.getChildren().add(durationTxt);
            borderPane.setTop(routeHBox);
            routeHBox.getChildren().add(imageView);
            routeHBox.getChildren().add(directionTxt);
            borderPane.getStyleClass().add("journey");
            routeHBox.getStyleClass().add("route");
            departureTxt.getStyleClass().add("departure");
            line.getStyleClass().add("deo-arr");
            durationHBox.getStyleClass().add("duration");
            pane = new Pane() {
                @Override
                public void layoutChildren() {
                    firstCircle.setRadius(3);
                    lastCircle.setRadius(3);
                    firstCircle.setCenterY(pane.getHeight()/2);
                    lastCircle.setCenterY(pane.getHeight()/2);
                    firstCircle.setCenterX(5);
                    lastCircle.setCenterX(pane.getWidth()-5);
                    line.setEndX(pane.getWidth() - 10);
                    line.setStartX(5);
                    line.setStartY(pane.getHeight() / 2);
                    line.setStartY(pane.getHeight() / 2);
                    line.setEndY(pane.getHeight() / 2);
                    for (Circle circle: circles) {
                        circle.setCenterY(pane.getHeight() / 2);
                        circle.setCenterX((double) circle.getUserData() * (pane.getWidth() - 10) + 5);
                    }
                }


            };
            pane.setPrefSize(0, 0);
            borderPane.setCenter(pane);




        }

        @Override
        public void updateItem(Journey journey, boolean empty){
            super.updateItem(journey,empty);
            if (empty || journey == null) {
                // Cellule vide : réinitialiser
                setText(null);
                setGraphic(null);
            } else {
                departureTxt.setText(FormatterFr.formatTime(journey.depTime()));
                arrivalTxt.setText(FormatterFr.formatTime(journey.arrTime()));
                durationTxt.setText(FormatterFr.formatDuration(journey.duration()));
                int temp = 0;
                while (!(journey.legs().get(temp) instanceof Journey.Leg.Transport)) {
                    temp += 1;
                }
                directionTxt.setText(FormatterFr.formatRouteDestination((Journey.Leg.Transport)
                                                                        journey.legs().get(temp)));
                imageView.setImage(VehicleIcons.iconFor(((Journey.Leg.Transport)
                                                            journey.legs().get(temp)).vehicle()));
                imageView.setFitHeight(20);
                imageView.setFitWidth(20);
                circles.clear();
                pane.getChildren().clear();
                pane.getChildren().add(firstCircle);
                pane.getChildren().add(lastCircle);
                pane.getChildren().add(line);
                for (Journey.Leg leg : journey.legs()) {
                    if (leg instanceof Journey.Leg.Foot) {
                        //System.out.println("hi");
                        Circle circle = new Circle();
                        circle.setRadius(3);
                        circle.getStyleClass().add("transfer");
                        circle.setUserData( ((double)(Duration.between(journey.depTime(),
                                leg.depTime()).toMinutes())/((double)journey.duration().toMinutes())));
                        //System.out.println("cerclepos "+circle.getUserData());
                        circles.add(circle);
                        pane.getChildren().add(circle);

                    }
                }

            }
            setGraphic(borderPane);


            }
        }
    }
