package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.converter.LocalTimeStringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

public record QueryUI(Node rootNode, ObservableValue<String> depStopO, ObservableValue<String> arrStopO,
                      ObservableValue<LocalDate> dateO, ObservableValue<LocalTime> timeO) {



    public static QueryUI create(StopIndex stopIndex){
        VBox root = new VBox();
        root.getStylesheets().add(QueryUI.class.getResource("/query.css").toExternalForm());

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
        DatePicker datePicker = new DatePicker(LocalDate.of(2025, Month.MARCH,18));
        datePicker.setPromptText("Date");
        datePicker.setId("date");
        //Time selection
        Label timeLabel = new Label("Time\u202f:");
        TextField timeField = new TextField();
        DateTimeFormatter timeToChain = new DateTimeFormatterBuilder().appendPattern("HH:mm").toFormatter();
        DateTimeFormatter chainToTime = DateTimeFormatter.ofPattern("HH:mm");
        LocalTimeStringConverter converter = new LocalTimeStringConverter(timeToChain, chainToTime);
        TextFormatter<LocalTime> txtFormatter = new TextFormatter<>(converter);
        timeField.setTextFormatter(txtFormatter);
        txtFormatter.valueProperty().subscribe(time -> {
            System.out.println(time);
        });
        timeField.setText(timeToChain.format(LocalTime.now()));

        hBox2.getChildren().addAll(dateLabel, datePicker, timeLabel, timeField);



        return new QueryUI(root,
                depStopField.stopO(),
                arrStopField.stopO(),
                datePicker.valueProperty(),
                txtFormatter.valueProperty());
    }


}
