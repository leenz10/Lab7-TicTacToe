package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX app of the game. It opens on the connection screen; the game screen
 * comes after a successful connection.
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("connect"), 460, 560);
        stage.setTitle("Tic-Tac-Toe");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * Closing the window: tell the server we left, so the other player goes back to waiting.
     */
    @Override
    public void stop() throws Exception {
        SimpleClient client = SimpleClient.getClient();
        if (client != null) {
            client.leave();
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch();
    }
}
