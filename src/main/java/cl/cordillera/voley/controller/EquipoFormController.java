package cl.cordillera.voley.controller;

import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.exception.ReglaNegocioException;
import cl.cordillera.voley.exception.ValidacionException;
import cl.cordillera.voley.model.Equipo;
import cl.cordillera.voley.repository.EquipoRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EquipoFormController {

    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbRama;
    @FXML private TextField txtDelegado;
    @FXML private TextField txtTelefono;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private EquipoRepository equipoRepository;
    private Equipo equipoCreado;

    @FXML
    public void initialize() {
        cmbRama.setItems(FXCollections.observableArrayList(
                Equipo.RAMA_DAMAS,
                Equipo.RAMA_VARONES,
                Equipo.RAMA_MIXTO
        ));
    }

    public void setEquipoRepository(EquipoRepository equipoRepository) {
        this.equipoRepository = equipoRepository;
    }

    public Equipo getEquipoCreado() {
        return equipoCreado;
    }

    @FXML
    private void handleGuardar() {
        try {
            Equipo nuevo = new Equipo(
                    txtNombre.getText(),
                    cmbRama.getValue(),
                    txtDelegado.getText(),
                    txtTelefono.getText()
            );
            equipoRepository.registrar(nuevo);
            this.equipoCreado = nuevo;
            cerrarVentana();
        } catch (ValidacionException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos invalidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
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
