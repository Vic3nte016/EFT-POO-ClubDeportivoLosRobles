package controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Inscripcion;
import repository.InscripcionRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PrincipalController {
    @FXML private Label totalInscripcionesLabel;
    @FXML private Label sumaCuotasLabel;
    @FXML private TextField busquedaField;
    @FXML private TableView<Inscripcion> inscripcionesTable;
    @FXML private TableColumn<Inscripcion, String> codColum;
    @FXML private TableColumn<Inscripcion, String> disColum;
    @FXML private TableColumn<Inscripcion, String> socioColum;
    @FXML private TableColumn<Inscripcion, String> estadoColum;
    @FXML private TableColumn<Inscripcion, String> cuotaColum;
    @FXML private Button editarButton;
    @FXML private Button eliminarButton;

    private final ObservableList<Inscripcion> inscripciones = FXCollections.observableArrayList();
    private Map<String, Integer> cuotas = Map.of();
    private final NumberFormat formatoPesos =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
    private InscripcionRepository repository;

    @FXML
    private void initialize() {
        codColum.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getIdentificador()));
        disColum.setCellValueFactory(celda ->
                new SimpleStringProperty(nombreDisciplina(celda.getValue().getDisciplina())));
        socioColum.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getSocio().getNombreCompleto()));
        estadoColum.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getEstado()));
        cuotaColum.setCellValueFactory(celda ->
                new SimpleStringProperty(pesos(cuotas.get(celda.getValue().getIdentificador()))));
        // Orden numerico aunque la celda muestre texto con formato de pesos
        cuotaColum.setComparator((a, b) -> Long.compare(
                Long.parseLong(a.replaceAll("[^0-9]", "")),
                Long.parseLong(b.replaceAll("[^0-9]", ""))));

        FilteredList<Inscripcion> filtradas = new FilteredList<>(inscripciones);
        SortedList<Inscripcion> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(inscripcionesTable.comparatorProperty());
        inscripcionesTable.setItems(ordenadas);
        busquedaField.textProperty().addListener((observable, anterior, nuevo) -> {
            String texto = nuevo.trim().toLowerCase(Locale.ROOT);
            filtradas.setPredicate(i ->
                    i.getIdentificador().toLowerCase(Locale.ROOT).contains(texto)
                    || i.getSocio().getNombreCompleto().toLowerCase(Locale.ROOT).contains(texto)
                    || i.getSocio().getRut().toLowerCase(Locale.ROOT).contains(texto));
        });
        editarButton.disableProperty().bind(
                inscripcionesTable.getSelectionModel().selectedItemProperty().isNull());
        eliminarButton.disableProperty().bind(editarButton.disableProperty());
    }

    public void configurar(InscripcionRepository repository) {
        this.repository = repository;
        recargar();
    }

    private void recargar() {
        try {
            // Vuelve a leer MySQL y actualiza la tabla con las cuotas calculadas
            List<Inscripcion> datos = repository.listar();
            cuotas = repository.calcularCuotas(datos);
            inscripciones.setAll(datos);

            // I4 usa todos los registros, aunque la busqueda muestre solo algunos
            long suma = 0;
            for (int cuota : cuotas.values()) {
                suma += cuota;
            }
            totalInscripcionesLabel.setText("Total de inscripciones: " + datos.size());
            sumaCuotasLabel.setText("Suma de cuotas mensuales: " + pesos(suma));
        } catch (SQLException | IllegalArgumentException error) {
            mostrarError("No se pudieron cargar los datos", error);
        }
    }

    @FXML
    private void abrirFormu() {
        abrirFormu(null);
    }

    @FXML
    private void editar() {
        Inscripcion seleccionada = inscripcionesTable.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormu(seleccionada);
        }
    }

    private void abrirFormu(Inscripcion seleccionada) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/formu.fxml"));
            Parent contenido = loader.load();
            FormularioInscripcionController formulario = loader.getController();
            formulario.configurar(repository, seleccionada);

            Stage ventana = new Stage();
            ventana.initOwner(inscripcionesTable.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(seleccionada == null ? "Nueva inscripción" : "Editar inscripción");
            ventana.setScene(new Scene(contenido, 530, 640));
            ventana.showAndWait();
            if (formulario.seGuardo()) {
                recargar();
            }
        } catch (IOException | SQLException | IllegalArgumentException error) {
            mostrarError("No se pudo abrir el formulario", error);
        }
    }

    @FXML
    private void eliminar() {
        Inscripcion seleccionada = inscripcionesTable.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }

        Alert aviso = new Alert(Alert.AlertType.CONFIRMATION);
        aviso.initOwner(inscripcionesTable.getScene().getWindow());
        aviso.setTitle("Eliminar inscripción");
        aviso.setHeaderText("¿Eliminar " + seleccionada.getIdentificador() + "?");
        aviso.setContentText("Se borrará la inscripción seleccionada.");
        if (aviso.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getIdentificador());
                recargar();
            } catch (SQLException error) {
                mostrarError("No se pudo eliminar la inscripción", error);
            }
        }
    }

    private String pesos(long monto) {
        return "$" + formatoPesos.format(monto);
    }

    private String nombreDisciplina(String disciplina) {
        return switch (disciplina) {
            case "Futbol" -> "Fútbol";
            case "Natacion" -> "Natación";
            default -> disciplina;
        };
    }

    private void mostrarError(String titulo, Exception error) {
        Alert aviso = new Alert(Alert.AlertType.ERROR);
        aviso.initOwner(inscripcionesTable.getScene().getWindow());
        aviso.setTitle(titulo);
        aviso.setHeaderText(titulo);
        aviso.setContentText(error.getMessage());
        aviso.showAndWait();
    }
}
