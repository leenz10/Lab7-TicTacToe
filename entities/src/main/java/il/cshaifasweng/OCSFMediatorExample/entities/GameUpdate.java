package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * The game as one player should see it. The server sends one of these to each player
 * every time something changes. The two players get slightly different copies,
 * because "your symbol" and "is it your turn" are different for each of them.
 */
public class GameUpdate implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Status {
        WAITING_FOR_OPPONENT,   // only one player is connected
        PLAYING,                // game in progress
        YOU_WON,
        YOU_LOST,
        DRAW,
        GAME_FULL               // two players are already playing, this client can't join
    }

    private final Status status;

    // 9 squares, each 'X', 'O' or ' ' (empty)
    private final char[] board;

    // 'X' or 'O' for this player, ' ' while waiting
    private final char mySymbol;

    private final boolean myTurn;

    // the three winning squares, or null if nobody won (so the client can highlight them)
    private final int[] winningLine;

    public GameUpdate(Status status, char[] board, char mySymbol, boolean myTurn, int[] winningLine) {
        this.status = status;
        this.board = board.clone();
        this.mySymbol = mySymbol;
        this.myTurn = myTurn;
        this.winningLine = winningLine == null ? null : winningLine.clone();
    }

    public Status getStatus() {
        return status;
    }

    public char[] getBoard() {
        return board.clone();
    }

    public char getMySymbol() {
        return mySymbol;
    }

    public boolean isMyTurn() {
        return myTurn;
    }

    public int[] getWinningLine() {
        return winningLine == null ? null : winningLine.clone();
    }
}
