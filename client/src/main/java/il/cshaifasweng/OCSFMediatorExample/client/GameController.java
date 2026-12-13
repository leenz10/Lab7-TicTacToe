package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/**
 * The game screen. It only draws what the server sends and passes clicks to the server;
 * all the rules (turns, winning) are checked on the server.
 */
public class GameController {

    @FXML
    private GridPane board;

    @FXML
    private Label symbolLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Button newGameButton;

    private final Button[] cells = new Button[9];

    // the last state from the server, used to ignore clicks that can't be played
    private GameUpdate current;

    @FXML
    void initialize() {
        for (int i = 0; i < 9; i++) {
            Button cell = new Button(" ");
            cell.getStyleClass().add("cell");
            cell.setDisable(true);
            int index = i;
            cell.setOnAction(e -> onCellClick(index));
            cells[i] = cell;
            board.add(cell, i % 3, i / 3);
        }

        // subscribe to messages from the server, then tell the server we want to play
        EventBus.getDefault().register(this);
        try {
            SimpleClient.getClient().sendToServer("add client");
        } catch (IOException e) {
            statusLabel.setText("Could not reach the server");
        }
    }

    private void onCellClick(int index) {
        if (current == null || !current.isMyTurn() || current.getBoard()[index] != ' ') {
            return;
        }
        // lock the board until the server answers, so a double click can't send two moves
        setBoardEnabled(false);
        try {
            SimpleClient.getClient().sendToServer(new Move(index));
        } catch (IOException e) {
            statusLabel.setText("Could not send the move");
        }
    }

    @FXML
    void onNewGame(ActionEvent event) {
        try {
            SimpleClient.getClient().sendToServer("#newgame");
        } catch (IOException e) {
            statusLabel.setText("Could not reach the server");
        }
    }

    // EventBus calls these on the client's network thread, so the screen is updated with runLater

    @Subscribe
    public void onGameUpdate(GameUpdateEvent event) {
        Platform.runLater(() -> show(event.getUpdate()));
    }

    @Subscribe
    public void onConnectionLost(ConnectionLostEvent event) {
        Platform.runLater(() -> {
            statusLabel.setText("Connection to the server was lost");
            setBoardEnabled(false);
            newGameButton.setVisible(false);
        });
    }

    private void show(GameUpdate update) {
        current = update;
        char[] marks = update.getBoard();
        for (int i = 0; i < 9; i++) {
            cells[i].setText(String.valueOf(marks[i]));
            cells[i].getStyleClass().removeAll("x", "o", "win");
            if (marks[i] == 'X') {
                cells[i].getStyleClass().add("x");
            } else if (marks[i] == 'O') {
                cells[i].getStyleClass().add("o");
            }
        }
        int[] line = update.getWinningLine();
        if (line != null) {
            for (int i : line) {
                cells[i].getStyleClass().add("win");
            }
        }

        symbolLabel.setText(update.getMySymbol() == ' ' ? "" : "You are " + update.getMySymbol());
        statusLabel.setText(statusText(update));
        setBoardEnabled(update.isMyTurn());

        GameUpdate.Status status = update.getStatus();
        newGameButton.setVisible(status == GameUpdate.Status.YOU_WON
                || status == GameUpdate.Status.YOU_LOST || status == GameUpdate.Status.DRAW);
    }

    private static String statusText(GameUpdate update) {
        switch (update.getStatus()) {
            case WAITING_FOR_OPPONENT:
                return "Waiting for another player to connect...";
            case PLAYING:
                return update.isMyTurn() ? "Your turn" : "Opponent's turn";
            case YOU_WON:
                return "You won!";
            case YOU_LOST:
                return "You lost";
            case DRAW:
                return "It's a draw";
            case GAME_FULL:
                return "Two players are already playing. Try again later.";
            default:
                return "";
        }
    }

    // only empty squares are clickable, and only on your turn
    private void setBoardEnabled(boolean enabled) {
        char[] marks = current == null ? new char[9] : current.getBoard();
        for (int i = 0; i < 9; i++) {
            cells[i].setDisable(!enabled || marks[i] != ' ');
        }
    }
}
