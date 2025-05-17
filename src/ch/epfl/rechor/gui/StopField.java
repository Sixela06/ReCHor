package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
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

                    Subscription boundsSub = textField.boundsInLocalProperty().subscribe(bounds -> {
                        Point2D textFieldPos =
                                textField.localToScreen(
                                        bounds.getMinX(),
                                        bounds.getMaxY()
                                );
                        if (textFieldPos != null) {
                            popup.setAnchorX(textFieldPos.getX());
                            popup.setAnchorY(textFieldPos.getY());
                        }
                    });


                    subscriptions.add(textSub);
                    subscriptions.add(boundsSub);
                    popup.show(textField, 0,0);
                    suggestionsLV.setPrefWidth(240);
                }
            }
            else{
                String currentSelection = suggestionsLV.getSelectionModel().getSelectedItem();
                if (currentSelection != null && !suggestionsLV.getItems().isEmpty()){
                    textField.setText(suggestionsLV.getSelectionModel().getSelectedItem());
                } else if (suggestionsLV.getItems().isEmpty()) {
                    textField.setText("");
                }

                subscriptions.forEach(Subscription::unsubscribe);
                popup.hide();
            }
        });

        return new StopField(textField, new SimpleObjectProperty<>("Lausanne"));
    }


    public void setTo(String stopName){
        textField.setText(stopName);
    }
}
