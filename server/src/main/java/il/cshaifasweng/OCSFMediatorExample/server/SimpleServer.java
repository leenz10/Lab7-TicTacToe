package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate.Status;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

/**
 * The game server. It holds the one game, checks every move,
 * and sends each player an updated view of the board after every change.
 *
 * Every client connection runs on its own thread in OCSF, so all the methods that
 * touch the game are synchronized: only one message is handled at a time.
 */
public class SimpleServer extends AbstractServer {

    // the (at most two) players, in the order they joined
    private final List<ConnectionToClient> players = new ArrayList<>();

    // which symbol each player has in the current game
    private final Map<ConnectionToClient, Character> symbols = new HashMap<>();

    private final TicTacToeGame game = new TicTacToeGame();
    private final Random random = new Random();

    public SimpleServer(int port) {
        super(port);
    }

    @Override
    protected synchronized void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (msg instanceof Move) {
            handleMove((Move) msg, client);
            return;
        }

        String text = msg.toString();
        if (text.startsWith("add client")) {
            addPlayer(client);
        } else if (text.startsWith("remove client")) {
            removePlayer(client);
        } else if (text.startsWith("#newgame")) {
            // either player can start a new game once the current one is over
            if (players.size() == 2 && game.isOver()) {
                startNewGame();
            }
        }
    }

    private void addPlayer(ConnectionToClient client) {
        if (players.contains(client)) {
            return;
        }
        if (players.size() == 2) {
            send(client, new GameUpdate(Status.GAME_FULL, game.getBoard(), ' ', false, null));
            System.out.println("A third client tried to join and was turned away");
            return;
        }

        players.add(client);
        System.out.println("Player joined (" + players.size() + "/2)");

        if (players.size() == 1) {
            // alone for now: wait until someone else connects
            send(client, new GameUpdate(Status.WAITING_FOR_OPPONENT, game.getBoard(), ' ', false, null));
        } else {
            startNewGame();
        }
    }

    /**
     * Both players are here: X and O are given out at random, and who plays first is random too.
     */
    private void startNewGame() {
        boolean firstGetsX = random.nextBoolean();
        symbols.put(players.get(0), firstGetsX ? 'X' : 'O');
        symbols.put(players.get(1), firstGetsX ? 'O' : 'X');

        char firstTurn = random.nextBoolean() ? 'X' : 'O';
        game.reset(firstTurn);

        System.out.println("New game started, " + firstTurn + " plays first");
        broadcastState();
    }

    private void handleMove(Move move, ConnectionToClient client) {
        Character symbol = symbols.get(client);
        if (players.size() < 2 || symbol == null) {
            return;
        }
        // the game itself refuses a move that is out of turn, on a taken square, or after the end
        if (game.play(symbol, move.getCell())) {
            System.out.println(symbol + " played square " + move.getCell());
            broadcastState();
        }
    }

    /**
     * A player left (pressed X or lost the connection). The other player goes back to waiting,
     * and the next one to connect starts a fresh game with them.
     */
    private void removePlayer(ConnectionToClient client) {
        if (!players.remove(client)) {
            return;
        }
        symbols.clear();
        game.reset('X');
        System.out.println("Player left (" + players.size() + "/2)");

        for (ConnectionToClient remaining : players) {
            send(remaining, new GameUpdate(Status.WAITING_FOR_OPPONENT, game.getBoard(), ' ', false, null));
        }
    }

    /**
     * Sends every player the board from their own point of view.
     */
    private void broadcastState() {
        for (ConnectionToClient player : players) {
            char mySymbol = symbols.get(player);
            Status status;
            if (game.getWinner() != ' ') {
                status = (game.getWinner() == mySymbol) ? Status.YOU_WON : Status.YOU_LOST;
            } else if (game.isDraw()) {
                status = Status.DRAW;
            } else {
                status = Status.PLAYING;
            }
            boolean myTurn = status == Status.PLAYING && game.getTurn() == mySymbol;
            send(player, new GameUpdate(status, game.getBoard(), mySymbol, myTurn, game.getWinningLine()));
        }
    }

    private void send(ConnectionToClient client, Object msg) {
        try {
            client.sendToClient(msg);
        } catch (IOException e) {
            System.out.println("Could not send to a client: " + e.getMessage());
        }
    }

    // OCSF calls these when a client's connection ends without a "remove client" message
    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        removePlayer(client);
    }

    @Override
    protected synchronized void clientException(ConnectionToClient client, Throwable exception) {
        removePlayer(client);
    }

    @Override
    protected void serverStarted() {
        System.out.println("server is listening on port " + getPort());
    }
}
