package cl.cordillera.voley.controller;

import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.exception.ReglaNegocioException;
import cl.cordillera.voley.exception.ValidacionException;
import cl.cordillera.voley.model.Entrenamiento;
import cl.cordillera.voley.model.Equipo;
import cl.cordillera.voley.model.PartidoAmistoso;
import cl.cordillera.voley.model.Reserva;
import cl.cordillera.voley.model.Torneo;
import cl.cordillera.voley.repository.EquipoRepository;
import cl.cordillera.voley.repository.ReservaRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ReservaFormController {

    @FXML private Label lblTituloForm;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Equipo> cmbEquipo;
    @FXML private Button btnNuevoEquipo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHoraInicio;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxEntrenamiento;
    @FXML private TextField txtJugadores;
    @FXML private ComboBox<String> cmbNivel;

    @FXML private VBox boxPartido;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private ComboBox<Integer> cmbSets;

    @FXML private VBox boxTorneo;
    @FXML private TextField txtEquiposInscritos;
    @FXML private TextField txtCanchas;

    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private ReservaRepository reservaRepository;
    private EquipoRepository equipoRepository;
    private Reserva reservaOriginal;
    private boolean guardadoExitoso = false;

    private final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("H:mm");

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                Entrenamiento.TIPO,
                PartidoAmistoso.TIPO,
                Torneo.TIPO
        ));
        cmbEstado.setItems(FXCollections.observableArrayList(
                Reserva.ESTADO_SOLICITADA,
                Reserva.ESTADO_CONFIRMADA,
                Reserva.ESTADO_JUGADA,
                Reserva.ESTADO_CANCELADA
        ));
        cmbNivel.setItems(FXCollections.observableArrayList(
                Entrenamiento.NIVEL_INICIAL,
                Entrenamiento.NIVEL_INTERMEDIO,
                Entrenamiento.NIVEL_AVANZADO
        ));
        cmbCategoria.setItems(FXCollections.observableArrayList(
                Equipo.RAMA_DAMAS,
                Equipo.RAMA_VARONES,
                Equipo.RAMA_MIXTO
        ));
        cmbSets.setItems(FXCollections.observableArrayList(3, 5));

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarSeccionesPorTipo(nuevo));
        cmbTipo.setValue(Entrenamiento.TIPO);
        actualizarSeccionesPorTipo(Entrenamiento.TIPO);
    }

    public void inicializarDatos(ReservaRepository reservaRepository,
                                 EquipoRepository equipoRepository,
                                 Reserva reservaAEditar) {
        this.reservaRepository = reservaRepository;
        this.equipoRepository = equipoRepository;
        this.reservaOriginal = reservaAEditar;

        cargarEquipos(null);

        if (reservaAEditar == null) {
            lblTituloForm.setText("Registrar Nueva Reserva");
            cmbEstado.setValue(Reserva.ESTADO_SOLICITADA);
            cmbEstado.setDisable(true);
            dpFecha.setValue(LocalDate.now());
        } else {
            lblTituloForm.setText("Editar Reserva " + reservaAEditar.getCodigo());
            cargarReservaEnFormulario(reservaAEditar);
        }
    }

    private void cargarEquipos(Equipo seleccionar) {
        try {
            List<Equipo> equipos = equipoRepository.obtenerTodos();
            cmbEquipo.setItems(FXCollections.observableArrayList(equipos));
            if (seleccionar != null) {
                cmbEquipo.setValue(seleccionar);
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    private void cargarReservaEnFormulario(Reserva r) {
        txtCodigo.setText(r.getCodigo());
        txtCodigo.setDisable(true);

        cmbTipo.setValue(r.getTipo());
        cmbTipo.setDisable(true);
        cmbEquipo.setValue(r.getEquipo());
        dpFecha.setValue(r.getFecha());
        txtHoraInicio.setText(r.getHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm")));
        txtDuracion.setText(String.valueOf(r.getDuracionHoras()));
        cmbEstado.setValue(r.getEstado());
        cmbEstado.setDisable(false);

        if (r instanceof Entrenamiento) {
            Entrenamiento ent = (Entrenamiento) r;
            txtJugadores.setText(String.valueOf(ent.getNumeroJugadores()));
            cmbNivel.setValue(ent.getNivelGrupo());
        } else if (r instanceof PartidoAmistoso) {
            PartidoAmistoso pa = (PartidoAmistoso) r;
            cmbCategoria.setValue(pa.getCategoria());
            cmbSets.setValue(pa.getSetsDisputar());
        } else if (r instanceof Torneo) {
            Torneo tor = (Torneo) r;
            txtEquiposInscritos.setText(String.valueOf(tor.getEquiposInscritos()));
            txtCanchas.setText(String.valueOf(tor.getCanchasUtilizadas()));
        }
    }

    private void actualizarSeccionesPorTipo(String tipo) {
        boolean esEntrenamiento = Entrenamiento.TIPO.equals(tipo);
        boolean esPartido = PartidoAmistoso.TIPO.equals(tipo);
        boolean esTorneo = Torneo.TIPO.equals(tipo);

        boxEntrenamiento.setDisable(!esEntrenamiento);
        boxPartido.setDisable(!esPartido);
        boxTorneo.setDisable(!esTorneo);
    }

    @FXML
    private void handleNuevoEquipo() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/EquipoFormView.fxml"));
            Parent root = loader.load();

            EquipoFormController controller = loader.getController();
            controller.setEquipoRepository(equipoRepository);

            Stage stage = new Stage();
            stage.setTitle("Nuevo Equipo");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(btnNuevoEquipo.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.getEquipoCreado() != null) {
                cargarEquipos(controller.getEquipoCreado());
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario de equipo.");
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            Reserva reserva = construirReservaDesdeFormulario();

            if (reservaOriginal == null) {
                reservaRepository.registrar(reserva);
            } else {
                reservaRepository.actualizar(reserva);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (ValidacionException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos invalidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private Reserva construirReservaDesdeFormulario() throws ValidacionException {
        String codigo = txtCodigo.getText();
        String tipo = cmbTipo.getValue();
        Equipo equipo = cmbEquipo.getValue();
        LocalDate fecha = dpFecha.getValue();
        String estado = cmbEstado.getValue();

        LocalTime horaInicio;
        try {
            if (txtHoraInicio.getText() == null || txtHoraInicio.getText().trim().isEmpty()) {
                throw new ValidacionException("Debe ingresar la hora de inicio (formato HH:mm).");
            }
            horaInicio = LocalTime.parse(txtHoraInicio.getText().trim(), formatoHora);
        } catch (DateTimeParseException e) {
            throw new ValidacionException("La hora de inicio debe tener formato HH:mm (ej: 18:30).");
        }

        int duracion = leerEntero(txtDuracion.getText(), "La duracion debe ser un numero entero entre 1 y 6.");

        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar un tipo de reserva.");
        }

        if (Entrenamiento.TIPO.equals(tipo)) {
            int jugadores = leerEntero(txtJugadores.getText(),
                    "El numero de jugadores debe ser un numero entero entre 6 y 24.");
            return new Entrenamiento(codigo, fecha, horaInicio, duracion, estado, equipo,
                    jugadores, cmbNivel.getValue());
        } else if (PartidoAmistoso.TIPO.equals(tipo)) {
            Integer sets = cmbSets.getValue();
            if (sets == null) {
                throw new ValidacionException("Debe seleccionar la cantidad de sets (3 o 5).");
            }
            return new PartidoAmistoso(codigo, fecha, horaInicio, duracion, estado, equipo,
                    cmbCategoria.getValue(), sets);
        } else if (Torneo.TIPO.equals(tipo)) {
            int equiposInscritos = leerEntero(txtEquiposInscritos.getText(),
                    "Los equipos inscritos deben ser un numero entero entre 4 y 16.");
            int canchas = leerEntero(txtCanchas.getText(),
                    "Las canchas utilizadas deben ser un numero entero entre 1 y 4.");
            return new Torneo(codigo, fecha, horaInicio, duracion, estado, equipo,
                    equiposInscritos, canchas);
        } else {
            throw new ValidacionException("Tipo de reserva no reconocido.");
        }
    }

    private int leerEntero(String texto, String mensajeError) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(mensajeError);
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
