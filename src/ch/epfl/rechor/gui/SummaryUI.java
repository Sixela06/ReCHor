package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.Json;
import ch.epfl.rechor.journey.Journey;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * this methode sets the graphic representation of the Scroll panel of our interface.
 * @param rootNode represents the listview of our journey list which is Observable.
 * @param selectedJourneyO represents the selected journey the scroll panel will show as first.
 */

public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {
    /**
     * this methode creates an SummaryUI from a List of journey which is observable
     * and from a given time which is also Observable.
     * @param journeys represents the list journey that will give us all the needed infos.
     * @param time represents the earliest our journey can start, the scroll panel will go
     *             to a journey that starts after the given time. if there isn't any,
     *             it will go to the last journey.
     * @return an instance of SummaryUI
     */
    public static SummaryUI create(ObservableValue<List<Journey>> journeys,
                                   ObservableValue<LocalTime> time){
        //Create ListView
        ListView<Journey> listView = new ListView<>();
        listView.getStylesheets().add("summary.css");
        listView.setCellFactory(lv -> new JourneyCell());

        //Uptdate when journeys (journey list) changes
        journeys.subscribe((oV)->{
            ObservableList<Journey> journeysO = FXCollections.observableList(journeys.getValue());
            listView.setItems(journeysO);
        });

        //Update when time changes
        time.subscribe(t -> {
            journeySelection(listView, time.getValue());
        });
        return new SummaryUI(listView,listView.getSelectionModel().selectedItemProperty());
    }

    /**
     * This methode selects the correct journey we want to scroll to first
     * which is the first one after the time given in SummaryUI.
     * @param listView list of journeys we want to find our selectedjourney in.
     * @param time represent the time which the departure time of the selected journey will have to be after
     */
    private static void journeySelection(ListView<Journey> listView,LocalTime time) {
        if (time != null) {
            //finding the first journey that has a departure time that is after the given parm time.
            Journey selectedJourney = null;
            for (Journey j : listView.getItems()) {
                LocalTime depTime = j.depTime().toLocalTime();
                if (!depTime.isBefore(time)) {
                    selectedJourney = j;
                    break;
                }
            }
            //choses as selectedjourney the one found before, if it hasn't been found, we select the last journey
            listView.getSelectionModel().select(
                    selectedJourney != null ? selectedJourney : listView.getItems().getLast()
            );
            //Scroll pane goes to the selected journey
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
        private final Circle firstCircle = new Circle();
        private final Circle lastCircle = new Circle();
        private final Group groupCircle = new Group();
        private static final int CIRCLE_RADIUS = 3;
        private static final int MARGIN = 5;
        private static final int ICON_SIDE_LENGTH = 20;


        public JourneyCell(){
            //binding leaves to borderPane
            borderPane.setLeft(departureTxt);
            borderPane.setRight(arrivalTxt);
            borderPane.setBottom(durationHBox);
            borderPane.setTop(routeHBox);

            //adding durectionTxt to durationHBox
            durationHBox.getChildren().add(durationTxt);

            // setting routeHBox children
            routeHBox.getChildren().add(imageView);
            routeHBox.getChildren().add(directionTxt);

            //setting StyleClasses
            borderPane.getStyleClass().add("journey");
            durationHBox.getStyleClass().add("duration");
            routeHBox.getStyleClass().add("route");
            departureTxt.getStyleClass().add("departure");
            line.getStyleClass().add("deo-arr");
        }

        @Override
        protected void updateItem(Journey journey, boolean empty){
            //calling super methode
            super.updateItem(journey,empty);
            //dealing with null cass, show nothing.
            if (empty || journey == null) {
                setText(null);
                setGraphic(null);
            } else {
                Journey.Leg firstTranspLeg = getFirstTransportLeg(journey.legs());
                //setting the departure, arrival and duration time in Fr format the the Txt.
                departureTxt.setText(FormatterFr.formatTime(journey.depTime()));
                arrivalTxt.setText(FormatterFr.formatTime(journey.arrTime()));
                durationTxt.setText(FormatterFr.formatDuration(journey.duration()));

                //using methode firstTransportLeg to write the direction of the first transport in directionTxt
                directionTxt.setText(FormatterFr.formatRouteDestination((Journey.Leg.Transport)
                        firstTranspLeg));

                //setting image of icone using FirstTransportLeg and choosing its size.
                imageView.setImage(VehicleIcons.iconFor(((Journey.Leg.Transport)firstTranspLeg).vehicle()));
                imageView.setFitHeight(ICON_SIDE_LENGTH);
                imageView.setFitWidth(ICON_SIDE_LENGTH);

                //clearing lists
                circles.clear();
                groupCircle.getChildren().clear();

                //Create an anonymous subclass of Pane overriding layoutChldren()
                Pane pane = new Pane() {
                    private double HEIGHT ;
                    private double WIDTH ;

                    /**
                     * This methode centers the circles in the X axis using a same formula.
                     * @param circle represents the given circle we want to center.
                     * @return the double x which is the between the circle center and 0.
                     */
                    private double centerXCircle(Circle circle){
                        return (Double) circle.getUserData() * (WIDTH - 2* MARGIN)+ MARGIN;
                    }
                    @Override
                    public void layoutChildren() {
                        //setting constant of Height and WIDTH
                        HEIGHT = this.getHeight()/2;
                        WIDTH = this.getWidth();

                        //placing first and last circle
                        firstCircle.setRadius(CIRCLE_RADIUS);
                        lastCircle.setRadius(CIRCLE_RADIUS);
                        firstCircle.setCenterY(HEIGHT);
                        lastCircle.setCenterY(HEIGHT);
                        firstCircle.setCenterX(MARGIN);
                        lastCircle.setCenterX(WIDTH- MARGIN);

                        //Placing line
                        line.setStartX(MARGIN);
                        line.setEndX(WIDTH - MARGIN);
                        line.setStartY(HEIGHT);
                        line.setEndY(HEIGHT);

                        //Placing intermidiate stop circles
                        circles.forEach(circle ->{
                            circle.setCenterY(HEIGHT);
                            circle.setCenterX(centerXCircle(circle));
                        });

                    }
                };
                //set pane prefsize and set it in pane
                pane.setPrefSize(0,0);
                borderPane.setCenter(pane);

                //setting the line, first and last circle in the pane.,
                pane.getChildren().add(firstCircle);
                pane.getChildren().add(lastCircle);
                pane.getChildren().add(line);

                //finding intermediate stop and creating circle assigning them to list and Group
                List<Journey.Leg> legs = journey.legs();
                for (int i = 0; i < legs.size()-1; i++) {
                    if (legs.get(i) instanceof Journey.Leg.Foot foot) {
                        Circle circle = createCircle(foot ,journey);
                        circles.add(circle);
                        groupCircle.getChildren().add(circle);
                    }
                }
                //adds the group with every cricle in pane
                pane.getChildren().addAll(groupCircle.getChildren());
            }
            //setting borderpane graphic.
            setGraphic(borderPane);
        }

        /**
         * this methode finds the first Leg of a journey that is an instance of Transport.
         * @param legs represents the list of legs
         * @return the first leg of instance Transport.
         */
        private static Journey.Leg getFirstTransportLeg(List<Journey.Leg> legs){
            int temp = 0;
            while (!(legs.get(temp) instanceof Journey.Leg.Transport)) {
                temp += 1;
            }
            return legs.get(temp);
        }

        /**
         * this methode creates a circle form a given leg and journey with every info needed.
         * @param leg represent a leg from the journey.
         * @param journey represent the journey we will get infos from.
         * @return the circle with every information wanted
         */
        private Circle createCircle(Journey.Leg leg, Journey journey){
            Circle circle = new Circle();
            circle.setRadius(CIRCLE_RADIUS);
            circle.getStyleClass().add("transfer");
            circle.setUserData(distancePercentage(leg,journey));
            return circle;
        }

        /**
         * this methode returns the ratio percentage between the duration of a journey
         * and the current duration between the beggining of the journey and a given leg.
         * @param leg represents the leg we want to know the ratio with the overall journey duration
         * @param journey represent the duration we want to get the duration from.
         * @return a ratio percentage.
         */
        private double distancePercentage(Journey.Leg leg, Journey journey){
            return (double)(Duration.between(journey.depTime(),
                    leg.depTime()).toMinutes())/((double)journey.duration().toMinutes());
        }

    }
}