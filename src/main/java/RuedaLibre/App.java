package RuedaLibre;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/RuedaLibre/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1180, 720);
        scene.getStylesheets().add(App.class.getResource("/RuedaLibre/view/estilos.css").toExternalForm());
        stage.setTitle("Taller Ciclista RuedaLibre - Gestión de Mantenciones");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}