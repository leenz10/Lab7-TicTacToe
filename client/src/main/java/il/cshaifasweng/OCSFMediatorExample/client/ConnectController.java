package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * First screen: the user types the server's host and port and connects.
 * Needed because the address changes between computers (localhost / an IP / ngrok).
 */
public class ConnectController {

    @FXML
    private TextField hostField;

    @FXML
    private TextField portField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button connectButton;

    @FXML
    void onConnect(ActionEvent event) {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("Port must be a number");
            return;
        }
        if (host.isEmpty()) {
            errorLabel.setText("Please enter a host (for example localhost)");
            return;
        }

        connectButton.setDisable(true);
        errorLabel.setText("Connecting...");

        // connecting can take a few seconds (or fail after a timeout), so it runs off the JavaFX thread
        Thread connector = new Thread(() -> {
            try {
                SimpleClient.createClient(host, port).openConnection();
                Platform.runLater(() -> {
                    try {
                        App.setRoot("game");
                    } catch (IOException e) {
                        errorLabel.setText("Could not open the game screen");
                    }
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    errorLabel.setText("Could not connect to " + host + ":" + port
                            + ". Is the server running?");
                    connectButton.setDisable(false);
                });
            }
        }, "Connector");
        connector.setDaemon(true);
        connector.start();
    }
}
