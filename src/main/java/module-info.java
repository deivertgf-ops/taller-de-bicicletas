module RuedaLibre {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens RuedaLibre to javafx.fxml;
    opens RuedaLibre.controller to javafx.fxml;
    opens RuedaLibre.model to javafx.base;

    exports RuedaLibre;
}