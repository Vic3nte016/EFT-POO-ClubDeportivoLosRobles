package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class Main extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        Parent contenido = FXMLLoader.load(Main.class.getResource("/principal.fxml"));
        Scene escena = new Scene(contenido, 480, 280);

        ventana.setTitle("Club Deportivo Los Robles");
        ventana.setScene(escena);
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}