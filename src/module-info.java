module ReCHor {
    requires javafx.controls;
    requires java.desktop;
    requires java.net.http;
    requires transitive org.junit.jupiter.api;

    exports ch.epfl.rechor;
    exports ch.epfl.rechor.timetable;
    exports ch.epfl.rechor.gui;
    exports ch.epfl.rechor.journey;
    exports ch.epfl.rechor.timetable.mapped;
    exports ch.epfl.gui_debug;
}