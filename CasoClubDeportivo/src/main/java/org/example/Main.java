package org.example;

import dao.ConexionBD;
import dao.MySqlInscripcionDAO;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import controlador.PrincipalController;
import repository.InscripcionRepository;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage ventana) throws IOException {
        InscripcionRepository repository =
                new InscripcionRepository(new MySqlInscripcionDAO(new ConexionBD()));
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/principal.fxml"));
        Parent contenido = loader.load();
        PrincipalController controlador = loader.getController();

        ventana.setTitle("Club Deportivo Los Robles");
        ventana.setScene(new Scene(contenido, 790, 470));
        ventana.setMinWidth(650);
        ventana.setMinHeight(350);
        ventana.show();
        controlador.configurar(repository);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
