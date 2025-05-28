package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.converter.LocalDateStringConverter;
import javafx.util.converter.LocalTimeStringConverter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

public record QueryUI(Node rootNode, ObservableValue<String> depStopO,
                      ObservableValue<String> arrStopO, ObservableValue<LocalDate> dateO,
                      ObservableValue<LocalTime> timeO) {
    private static final LocalTime DEFAULT_TIME = LocalTime.now();
    private static final LocalDate DEFAULT_DATE = LocalDate.now();
    private static final String DATE_FORMAT = "dd.MM.yyyy";
    private static final String TIME_FORMAT = "HH:mm";


    /**
     * Builds the queryUI containing the textfields for the departure stop, arrival stop,
     * date and time
     * @param stopIndex the stopIndex object allowing to search for a station
     * @return a queryUI
     */
    public static QueryUI create(StopIndex stopIndex){
        VBox root = new VBox();
        root.getStylesheets().add("query.css");

        HBox hBox1 = new HBox(10);
        HBox hBox2 = new HBox(10);
        root.getChildren().addAll(hBox1, hBox2);


        //Depart
        Label depLabel = new Label("Départ\u202f:");
        StopField depStopField = StopField.create(stopIndex);
        TextField depTextField = depStopField.textField();
        depTextField.setPromptText("Nom de l'arrêt de départ");
        depTextField.setId("depStop");
        //-------------------------

        //Arrivee
        Label arrLabel = new Label("Arrivée\u202f:");
        StopField arrStopField = StopField.create(stopIndex);
        TextField arrTextField = arrStopField.textField();
        arrTextField.setPromptText("Nom de l'arrêt d'arrivée");

        Button switchButton = new Button("↔");
        switchButton.setOnAction(x -> {
            String dep = depTextField.getText();
            depStopField.setTo(arrTextField.getText());
            arrStopField.setTo(dep);
        });

        hBox1.getChildren().addAll(depLabel, depTextField ,switchButton, arrLabel, arrTextField);


        //Date Selection
        Label dateLabel = new Label("Date\u202f:");
        DatePicker datePicker = new DatePicker(DEFAULT_DATE);
        DateTimeFormatter dateToChain = DateTimeFormatter.ofPattern(DATE_FORMAT);
        DateTimeFormatter chainToDate = DateTimeFormatter.ofPattern(DATE_FORMAT);
        datePicker.setConverter(new LocalDateStringConverter(dateToChain, chainToDate));

        datePicker.setPromptText("Date");
        datePicker.setId("date");

        //Time selection
        Label timeLabel = new Label("Time\u202f:");
        TextField timeField = new TextField();
        DateTimeFormatter timeToChain = new DateTimeFormatterBuilder().appendPattern(TIME_FORMAT)
                                                                                    .toFormatter();
        DateTimeFormatter chainToTime = DateTimeFormatter.ofPattern(TIME_FORMAT);
        LocalTimeStringConverter converter = new LocalTimeStringConverter(timeToChain, chainToTime);
        TextFormatter<LocalTime> txtFormatter = new TextFormatter<>(converter);
        timeField.setTextFormatter(txtFormatter);
        timeField.setText(timeToChain.format(DEFAULT_TIME));

        hBox2.getChildren().addAll(dateLabel, datePicker, timeLabel, timeField);



        return new QueryUI(root,
                depStopField.stopO(),
                arrStopField.stopO(),
                datePicker.valueProperty(),
                txtFormatter.valueProperty());
    }


}
