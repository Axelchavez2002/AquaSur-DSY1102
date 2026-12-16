package cl.duoc.aquasur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class AquaSurApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("view/principal.fxml"));
        Scene scene = new Scene(loader.load(), 1160, 720);
        scene.getStylesheets().add(getClass().getResource("view/estilos.css").toExternalForm());
        stage.setTitle("AquaSur | Gestión de lavandería");
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }
}
