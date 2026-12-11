package controlador;


import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.Inscripcion;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrincipalController {
    @FXML
    private Label totalInscripcionesLabel;

    @FXML
    private Label sumaCuotasLabel;

    @FXML
    private TextField busquedaField;

    @FXML
    private TableView<Inscripcion> inscripcionesTable;

    @FXML
    private TableColumn<Inscripcion, String> codColum;

    @FXML
    private TableColumn<Inscripcion, String> socioColum;

    private final ObservableList<Inscripcion> inscripciones =
            FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        totalInscripcionesLabel.setText("Total de inscripciones: 0");
        sumaCuotasLabel.setText("Suma de cuotas mensuales: $0");

        codColum.setCellValueFactory(
                new PropertyValueFactory<>("identificador")
        );

        socioColum.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        celda.getValue().getSocio().getNombreCompleto()
                )
        );

        FilteredList<Inscripcion> inscripcionesFiltradas =
                new FilteredList<>(inscripciones, inscripcion -> true);

        inscripcionesTable.setItems(inscripcionesFiltradas);

        busquedaField.textProperty().addListener((observable, anterior, nuevo) -> {
            String texto = nuevo.trim().toLowerCase();

            inscripcionesFiltradas.setPredicate(inscripcion ->
                    texto.isEmpty()
                            || inscripcion.getIdentificador().toLowerCase().contains(texto)
                            || inscripcion.getSocio().getNombreCompleto()
                            .toLowerCase().contains(texto)
            );
        });
    }

    @FXML
    private void abrirFormu(ActionEvent evento) throws IOException {
        Parent contenido = FXMLLoader.load(
                getClass().getResource("/Formu.fxml")
        );

        Node boton = (Node) evento.getSource();
        Stage formu = new Stage();
        formu.initOwner(boton.getScene().getWindow());
        formu.initModality(Modality.WINDOW_MODAL);
        formu.setTitle("Nueva inscripción");
        formu.setScene(new Scene(contenido, 420, 240));
        formu.show();
    }
}