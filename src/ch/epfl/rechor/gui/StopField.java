package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.timetable.TimeTable;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;

import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;

import javafx.stage.Popup;
import javafx.util.Subscription;

import java.util.ArrayList;
import java.util.List;

public record StopField(TextField textField,  ObservableValue<String> stopO) {
    public StopField{

    }

    public static StopField create(StopIndex stopIndex) {

        TextField textField = new TextField();
        textField.setText("");
        textField.setEditable(true);
        Popup popup = new Popup();
        popup.setHideOnEscape(false);
        ListView<String> suggestionsLV = new ListView<>();
        ObservableValue<String> OText = textField.textProperty();
        suggestionsLV.setMaxHeight(240);
        suggestionsLV.setFocusTraversable(false);
        List<Subscription> subscriptions = new ArrayList<>();
        StringProperty stopO = new SimpleStringProperty("");

        textField.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            int currentIndex = suggestionsLV.getSelectionModel().getSelectedIndex();
            switch (event.getCode()) {
                case DOWN -> {
                    suggestionsLV.getSelectionModel().select(currentIndex+1);
                    event.consume();
                }
                case UP -> {
                    suggestionsLV.getSelectionModel().select(currentIndex-1);
                    event.consume();
                }
            }
            suggestionsLV.scrollTo(suggestionsLV.getSelectionModel().getSelectedIndex());
        });


        textField.focusedProperty().subscribe(selected -> {
            if (selected) {
                //System.out.println("selected");
                if (!popup.isShowing()) {
                    Subscription textSub = OText.subscribe(s -> {

                        List<String> suggestions = stopIndex.stopsMatching(s, 30);
                        ObservableList<String> Osuggestions = FXCollections.observableArrayList(suggestions);
                        popup.getContent().clear();
                        suggestionsLV.getItems().clear();
                        if (!suggestions.isEmpty()) {
                            popup.getContent().add(suggestionsLV);
                            suggestionsLV.getItems().addAll(Osuggestions);
                            suggestionsLV.getSelectionModel().select(0);
                        }


                    });
                    subscriptions.add(textSub);
                    if (!popup.isShowing()) {
                        popup.show(textField, 0,0);
                    }


                }
                Subscription boundsSub = textField.boundsInLocalProperty().subscribe(bounds -> {
                    //System.out.println("changed");
                    Point2D textFieldPos =
                            textField.localToScreen(
                                    bounds.getMinX(),
                                    bounds.getMaxY()
                            );
                    //System.out.println(textFieldPos.getX());
                    popup.setAnchorX(textFieldPos.getX());
                    popup.setAnchorY(textFieldPos.getY());
                });

                subscriptions.add(boundsSub);
                suggestionsLV.setPrefWidth(240);
            }
            else{
                popup.hide();
                String currentSelection = suggestionsLV.getSelectionModel().getSelectedItem();
                if (currentSelection != null && !suggestionsLV.getItems().isEmpty()){
                    textField.setText(currentSelection);
                    if (!stopO.getValue().equals(currentSelection)){
                        stopO.setValue(currentSelection);
                    }

                } else if (suggestionsLV.getItems().isEmpty()) {
                    textField.setText("");
                    if (!stopO.getValue().equals(currentSelection)){
                        stopO.setValue("");
                    }
                }

                subscriptions.forEach(Subscription::unsubscribe);


            }
        });

        return new StopField(textField, (ObservableValue<String>) stopO);
    }


    public void setTo(String stopName){
        if (stopO instanceof StringProperty){
            ((StringProperty) stopO).setValue(stopName);
        }
        textField.setText(stopName);
    }
}
