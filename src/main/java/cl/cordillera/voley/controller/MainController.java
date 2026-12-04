package cl.cordillera.voley.controller;

import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.exception.ReglaNegocioException;
import cl.cordillera.voley.model.Arbitrable;
import cl.cordillera.voley.model.Entrenamiento;
import cl.cordillera.voley.model.PartidoAmistoso;
import cl.cordillera.voley.model.Reserva;
import cl.cordillera.voley.model.Torneo;
import cl.cordillera.voley.repository.EquipoRepository;
import cl.cordillera.voley.repository.ReservaRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Button btnNuevaReserva;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Reserva> tblReservas;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colEquipo;
    @FXML private TableColumn<Reserva, String> colFechaHora;
    @FXML private TableColumn<Reserva, String> colDuracion;
    @FXML private TableColumn<Reserva, String> colArbitros;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, String> colMonto;

    @FXML private Label lblCantidadReservas;
    @FXML private Label lblTotalMonto;

    private ReservaRepository reservaRepository;
    private EquipoRepository equipoRepository;
    private final ObservableList<Reserva> listaObservable = FXCollections.observableArrayList();

    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");
    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosPorEstado();

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos",
                Entrenamiento.TIPO,
                PartidoAmistoso.TIPO,
                Torneo.TIPO
        ));
        cmbFiltroTipo.setValue("Todos");

        tblReservas.setItems(listaObservable);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    public void setRepositorios(ReservaRepository reservaRepository, EquipoRepository equipoRepository) {
        this.reservaRepository = reservaRepository;
        this.equipoRepository = equipoRepository;
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        colEquipo.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().getEquipo().getNombre() + " (" + dato.getValue().getEquipo().getDelegado() + ")"
        ));
        colFechaHora.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().getFecha().format(formatoFecha) + " " +
                        dato.getValue().getHoraInicio().format(formatoHora)
        ));
        colDuracion.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().getDuracionHoras() + " hr"
        ));
        colArbitros.setCellValueFactory(dato -> {
            Reserva r = dato.getValue();
            if (r instanceof Arbitrable) {
                Arbitrable arbitrable = (Arbitrable) r;
                return new SimpleStringProperty(String.valueOf(arbitrable.calcularCantidadArbitros()));
            }
            return new SimpleStringProperty("No aplica");
        });
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado()));
        colMonto.setCellValueFactory(dato -> {
            int monto = (reservaRepository != null)
                    ? reservaRepository.calcularMontoFinal(dato.getValue())
                    : dato.getValue().calcularCosto();
            return new SimpleStringProperty(formatoPesos.format(monto));
        });
    }

    private void configurarEstilosPorEstado() {
        tblReservas.setRowFactory(tv -> new TableRow<Reserva>() {
            @Override
            protected void updateItem(Reserva item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(
                        "estado-solicitada", "estado-confirmada", "estado-jugada", "estado-cancelada"
                );
                if (!empty && item != null) {
                    String estado = item.getEstado();
                    if (Reserva.ESTADO_SOLICITADA.equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-solicitada");
                    } else if (Reserva.ESTADO_CONFIRMADA.equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-confirmada");
                    } else if (Reserva.ESTADO_JUGADA.equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-jugada");
                    } else if (Reserva.ESTADO_CANCELADA.equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-cancelada");
                    }
                }
            }
        });
    }

    private void cargarDatosDesdeBD() {
        try {
            List<Reserva> todas = reservaRepository.obtenerTodas();
            aplicarFiltros();
            actualizarIndicadores(todas);
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    private void aplicarFiltros() {
        if (reservaRepository == null) return;
        List<Reserva> filtradas = reservaRepository.buscar(txtBuscar.getText(), cmbFiltroTipo.getValue());
        listaObservable.setAll(filtradas);
        tblReservas.refresh();
    }

    private void actualizarIndicadores(List<Reserva> todas) {
        lblCantidadReservas.setText("Reservas registradas: " + todas.size());
        int sumaTotal = reservaRepository.calcularTotalRecaudado(todas);
        lblTotalMonto.setText("Monto total acumulado: " + formatoPesos.format(sumaTotal));
    }

    @FXML
    private void handleNuevaReserva() {
        abrirFormularioReserva(null);
    }

    @FXML
    private void handleEditar() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione una reserva de la tabla para editar.");
            return;
        }
        abrirFormularioReserva(seleccionada);
    }

    @FXML
    private void handleEliminar() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione una reserva de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminacion");
        confirmacion.setHeaderText("Eliminar reserva " + seleccionada.getCodigo());
        confirmacion.setContentText("Esta seguro de eliminar la reserva del equipo " +
                seleccionada.getEquipo().getNombre() + "?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                reservaRepository.eliminar(seleccionada.getCodigo());
                cargarDatosDesdeBD();
            } catch (ReglaNegocioException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Operacion no permitida", e.getMessage());
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
            }
        }
    }

    private void abrirFormularioReserva(Reserva reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ReservaFormView.fxml"));
            Parent root = loader.load();

            ReservaFormController controller = loader.getController();
            controller.inicializarDatos(reservaRepository, equipoRepository, reservaAEditar);

            Stage stage = new Stage();
            stage.setTitle(reservaAEditar == null ? "Nueva Reserva" : "Editar Reserva " + reservaAEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblReservas.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
