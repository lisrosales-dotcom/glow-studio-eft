package cl.duoc.glowstudio;

import cl.duoc.glowstudio.controller.MainController;
import cl.duoc.glowstudio.dao.ClienteDAOImpl;
import cl.duoc.glowstudio.dao.ServicioDAOImpl;
import cl.duoc.glowstudio.repository.ServicioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        ServicioRepository repository =
                new ServicioRepository(new ServicioDAOImpl(), new ClienteDAOImpl());

        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("views/main_view.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 620);

        MainController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("GLOW STUDIO - Servicios del salón");
        stage.setMinWidth(820);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
