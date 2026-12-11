package controlador;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.stage.Stage;

public class FormularioInscripcionController {
    @FXML
    private void cancelar(ActionEvent evento) {
        Node boton = (Node) evento.getSource();
        Stage formu = (Stage) boton.getScene().getWindow();
        formu.close();
    }
}