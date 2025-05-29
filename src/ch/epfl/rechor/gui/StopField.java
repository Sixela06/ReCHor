package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Point2D;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Popup;
import javafx.util.Subscription;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates a StopField
 * @param textField
 * @param stopO
 */
public record StopField(TextField textField,  ObservableValue<String> stopO) {
    private static final int MAX_SUGGESTIONS = 30;
    private static final int POPUP_WIDTH = 240;
    private static final int POPUP_HEIGHT = 240;
    private static final String DEFAULT_TEXT = "";

    /**
     * Creates a StopField where it is possible to search for all stops indexed by the StopIndex
     * object
     * @param stopIndex the stopIndex
     * @return a StopField
     */
    public static StopField create(StopIndex stopIndex) {

        TextField textField = new TextField();
        textField.setText(DEFAULT_TEXT);
        textField.setEditable(true);
        Popup popup = new Popup();
        popup.setHideOnEscape(false);
        ListView<String> suggestionsLV = new ListView<>();
        ObservableValue<String> OText = textField.textProperty();
        suggestionsLV.setMaxHeight(POPUP_HEIGHT);
        suggestionsLV.setPrefWidth(POPUP_WIDTH);
        suggestionsLV.setFocusTraversable(false);
        List<Subscription> subscriptions = new ArrayList<>();
        StringProperty stopO = new SimpleStringProperty(DEFAULT_TEXT);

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
                    popup.show(textField.getScene().getWindow());
                }

                //When selected, set the popup anchor to be just under the textField
                Subscription boundsSub = textField.boundsInLocalProperty().subscribe(bounds -> {
                    Point2D textFieldPos =
                            textField.localToScreen(
                                    bounds.getMinX(),
                                    bounds.getMaxY()
                            );
                    popup.setAnchorX(textFieldPos.getX());
                    popup.setAnchorY(textFieldPos.getY());
                });

                subscriptions.add(boundsSub);


                // When selected, show the MAX_SUGGESTIONS number of suggestions in the popup preview
                Subscription textSub = OText.subscribe(s -> {
                    String request = s.isEmpty() ? "Aa" : s;
                    List<String> suggestions = stopIndex.stopsMatching(request, MAX_SUGGESTIONS);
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



            }
            else{
                // When unselected, hide the popup set the value to the textField and unsubscribe
                // all subscriptions
                popup.hide();
                boolean textIsEmpty = textField.getText().equals(DEFAULT_TEXT);
                String currentSelection = suggestionsLV.getSelectionModel().getSelectedItem();
                if (currentSelection != null && !suggestionsLV.getItems().isEmpty()
                                                                                && !textIsEmpty) {
                    textField.setText(currentSelection);
                    if (!stopO.getValue().equals(currentSelection)){
                        stopO.setValue(currentSelection);
                    }

                } else if (suggestionsLV.getItems().isEmpty() || textIsEmpty) {
                    textField.setText(DEFAULT_TEXT);
                    if (!stopO.getValue().equals(currentSelection)){
                        stopO.setValue(DEFAULT_TEXT);
                    }
                }

                subscriptions.forEach(Subscription::unsubscribe);


            }
        });

        return new StopField(textField, (ObservableValue<String>) stopO);
    }

    /**
     * Sets the StopField's value to the stopName
     * @param stopName the stopName to be set
     */
    public void setTo(String stopName){
        if (stopO instanceof StringProperty){
            ((StringProperty) stopO).setValue(stopName);
        }
        textField.setText(stopName);
    }
}
