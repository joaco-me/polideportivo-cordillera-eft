package cl.cordillera.voley;

import cl.cordillera.voley.controller.MainController;
import cl.cordillera.voley.dao.EquipoDAO;
import cl.cordillera.voley.dao.EquipoDAOImpl;
import cl.cordillera.voley.dao.ReservaDAO;
import cl.cordillera.voley.dao.ReservaDAOImpl;
import cl.cordillera.voley.repository.EquipoRepository;
import cl.cordillera.voley.repository.ReservaRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        EquipoDAO equipoDAO = new EquipoDAOImpl();
        ReservaDAO reservaDAO = new ReservaDAOImpl();

        EquipoRepository equipoRepository = new EquipoRepository(equipoDAO);
        ReservaRepository reservaRepository = new ReservaRepository(reservaDAO);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainView.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.setRepositorios(reservaRepository, equipoRepository);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());

        primaryStage.setTitle("Polideportivo Cordillera - Reservas de Voleibol");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
