package controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Inscripcion;
import modelo.InscripcionFutbol;
import modelo.InscripcionNatacion;
import modelo.InscripcionTenis;
import modelo.Socio;
import repository.InscripcionRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class FormularioInscripcionController {
    @FXML
    private TextField identificadorField;

    @FXML
    private ComboBox<String> disciplinaCombo;

    @FXML
    private ComboBox<Integer> temporadaCombo;

    @FXML
    private ComboBox<String> categoriaCombo;

    @FXML
    private ComboBox<String> diaCombo;

    @FXML
    private VBox futbolBox;

    @FXML
    private ComboBox<String> posicionCombo;

    @FXML
    private ComboBox<String> tallaCombo;

    @FXML
    private VBox natacionBox;

    @FXML
    private ComboBox<Integer> nivelCombo;

    @FXML
    private ComboBox<Integer> sesionesCombo;

    @FXML
    private VBox tenisBox;

    @FXML
    private ComboBox<Integer> clasesCombo;

    @FXML
    private CheckBox raquetaCheck;

    @FXML
    private ComboBox<Socio> socioCombo;

    @FXML
    private CheckBox socioNuevoCheck;

    @FXML
    private VBox socioNuevoBox;

    @FXML
    private TextField rutField;

    @FXML
    private TextField nombreCompletoField;

    @FXML
    private TextField telefonoField;

    @FXML
    private ComboBox<String> estadoCombo;

    @FXML
    private Label tituloLabel;

    private InscripcionRepository repository;
    private Inscripcion inscripcionOriginal;
    private boolean guardado;

    @FXML
    private void initialize() {
        disciplinaCombo.getItems().setAll("Futbol", "Natacion", "Tenis");
        temporadaCombo.getItems().setAll(2025, 2026, 2027, 2028, 2029, 2030);
        categoriaCombo.getItems().setAll("Juvenil", "Adulto", "Senior");
        diaCombo.getItems().setAll(
                "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado"
        );

        posicionCombo.getItems().setAll(InscripcionFutbol.POSICIONES);
        tallaCombo.getItems().setAll(InscripcionFutbol.TALLAS);
        estadoCombo.getItems().setAll(Inscripcion.ESTADOS);
        estadoCombo.setValue("Postulada");
        estadoCombo.setDisable(true);
        nivelCombo.getItems().setAll(1, 2, 3, 4, 5);
        sesionesCombo.getItems().setAll(1, 2, 3, 4, 5);
        clasesCombo.getItems().setAll(1, 2, 3, 4, 5, 6, 7, 8);
        raquetaCheck.setSelected(false);

        for (VBox caja : List.of(futbolBox, natacionBox, tenisBox, socioNuevoBox)) {
            caja.managedProperty().bind(caja.visibleProperty());
            mostrarCaja(caja, false);
        }

        disciplinaCombo.valueProperty().addListener((observable, anterior, disciplina) -> {
            mostrarCaja(futbolBox, "Futbol".equals(disciplina));
            mostrarCaja(natacionBox, "Natacion".equals(disciplina));
            mostrarCaja(tenisBox, "Tenis".equals(disciplina));
            actualizarEjemploCodigo();
        });
        temporadaCombo.valueProperty().addListener((observable, anterior, temporada) ->
                actualizarEjemploCodigo());

        socioNuevoCheck.selectedProperty().addListener((observable, anterior, registrarNuevo) -> {
            socioCombo.setDisable(registrarNuevo);
            mostrarCaja(socioNuevoBox, registrarNuevo);
        });
    }

    private void mostrarCaja(VBox caja, boolean mostrar) {
        caja.setVisible(mostrar);
        caja.setDisable(!mostrar);
    }

    private void actualizarEjemploCodigo() {
        String disciplina = disciplinaCombo.getValue();
        Integer temporada = temporadaCombo.getValue();
        if (disciplina != null && temporada != null) {
            String ejemplo = disciplina.substring(0, 3).toUpperCase(Locale.ROOT);
            identificadorField.setPromptText(ejemplo + "-" + temporada + "-001");
        }
    }

    public void configurar(InscripcionRepository repository, Inscripcion seleccionada)
            throws SQLException {
        this.repository = repository;
        this.inscripcionOriginal = seleccionada;
        List<Socio> socios = repository.listarSocios();
        socioCombo.getItems().setAll(socios);
        if (seleccionada == null) {
            socioNuevoCheck.setSelected(socios.isEmpty());
            return;
        }

        tituloLabel.setText("Editar inscripción");
        identificadorField.setText(seleccionada.getIdentificador());
        identificadorField.setEditable(false);
        disciplinaCombo.setValue(seleccionada.getDisciplina());
        disciplinaCombo.setDisable(true);
        temporadaCombo.setValue(seleccionada.getTemporada());
        temporadaCombo.setDisable(true);
        categoriaCombo.setValue(seleccionada.getCategoria());
        diaCombo.setValue(seleccionada.getDiaEntrenamiento());
        estadoCombo.setValue(seleccionada.getEstado());
        estadoCombo.setDisable(false);

        for (Socio socio : socios) {
            if (socio.getRut().equals(seleccionada.getSocio().getRut())) {
                socioCombo.setValue(socio);
                break;
            }
        }

        if (seleccionada instanceof InscripcionFutbol futbol) {
            posicionCombo.setValue(futbol.getPosicion());
            tallaCombo.setValue(futbol.getTalla());
        } else if (seleccionada instanceof InscripcionNatacion natacion) {
            nivelCombo.setValue(natacion.getNivel());
            sesionesCombo.setValue(natacion.getSesiones());
        } else if (seleccionada instanceof InscripcionTenis tenis) {
            clasesCombo.setValue(tenis.getClases());
            raquetaCheck.setSelected(tenis.isArriendaRaqueta());
        }
    }

    @FXML
    private void guardar() {
        try {
            // Toma los datos de la pantalla y comprueba que esten completos antes de guardar
            String codigo = identificadorField.getText().trim().toUpperCase(Locale.ROOT);
            String disciplina = disciplinaCombo.getValue();
            Integer temporada = temporadaCombo.getValue();
            String categoria = categoriaCombo.getValue();
            String dia = diaCombo.getValue();

            if (codigo.isEmpty()) {
                throw new IllegalArgumentException("Ingresa el codigo de la inscripcion.");
            }

            if (disciplina == null || temporada == null || categoria == null || dia == null) {
                throw new IllegalArgumentException(
                        "Selecciona la disciplina, la temporada, la categoria y el dia."
                );
            }

            Socio socio = socioCombo.getValue();

            if (socioNuevoCheck.isSelected()) {
                socio = new Socio(
                        rutField.getText().trim(),
                        nombreCompletoField.getText().trim(),
                        telefonoField.getText().trim()
                );
            }

            if (socio == null) {
                throw new IllegalArgumentException(
                        "Selecciona un socio o marca Registrar socio nuevo."
                );
            }

            Inscripcion inscripcion = crearInscripcion(
                    disciplina, codigo, socio, temporada, categoria, dia
            );
            // Si se abrio una inscripcion existente se actualiza Si no, se registra una nueva
            boolean socioNuevo = socioNuevoCheck.isSelected();
            if (inscripcionOriginal == null) {
                repository.registrar(inscripcion, socioNuevo);
            } else {
                inscripcion.setEstado(estadoCombo.getValue());
                repository.editar(inscripcion, socioNuevo);
            }
            guardado = true;
            cerrarFormu();
        } catch (IllegalArgumentException error) {
            mostrarAviso(Alert.AlertType.WARNING, "Revisa el formulario", error.getMessage());
        } catch (SQLException error) {
            mostrarAviso(Alert.AlertType.ERROR, "Error al guardar en MySQL", error.getMessage());
        }
    }

    private void mostrarAviso(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert aviso = new Alert(tipo);
        aviso.initOwner(identificadorField.getScene().getWindow());
        aviso.setTitle(titulo);
        aviso.setHeaderText(null);
        aviso.setContentText(mensaje);
        aviso.showAndWait();
    }

    private Inscripcion crearInscripcion(String disciplina, String codigo, Socio socio,
                                         int temporada, String categoria, String dia) {
        switch (disciplina) {
            case "Futbol":
                String posicion = posicionCombo.getValue();
                String talla = tallaCombo.getValue();

                if (posicion == null || talla == null) {
                    throw new IllegalArgumentException("Selecciona la posicion y la talla.");
                }

                return new InscripcionFutbol(
                        codigo, socio, temporada, categoria, dia, posicion, talla
                );

            case "Natacion":
                Integer nivel = nivelCombo.getValue();
                Integer sesiones = sesionesCombo.getValue();

                if (nivel == null || sesiones == null) {
                    throw new IllegalArgumentException("Selecciona el nivel y las sesiones.");
                }

                return new InscripcionNatacion(
                        codigo, socio, temporada, categoria, dia, nivel, sesiones
                );

            case "Tenis":
                Integer clases = clasesCombo.getValue();

                if (clases == null) {
                    throw new IllegalArgumentException("Selecciona las clases individuales.");
                }

                return new InscripcionTenis(
                        codigo, socio, temporada, categoria, dia, clases,
                        raquetaCheck.isSelected()
                );

            default:
                throw new IllegalArgumentException("Selecciona una disciplina valida.");
        }
    }

    public boolean seGuardo() {
        return guardado;
    }

    @FXML
    private void cancelar() {
        cerrarFormu();
    }

    private void cerrarFormu() {
        Stage formu = (Stage) identificadorField.getScene().getWindow();
        formu.close();
    }
}