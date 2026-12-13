package il.cshaifasweng.OCSFMediatorExample.server;

import java.util.Arrays;

/**
 * The rules of the game only: the board, whose turn it is and who won.
 * It knows nothing about the network, so it's easy to follow on its own.
 */
public class TicTacToeGame {

    // every way to win: 3 rows, 3 columns, 2 diagonals
    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private final char[] board = new char[9];
    private char turn;
    private char winner;          // 'X' / 'O', or ' ' while nobody won
    private int[] winningLine;    // the 3 winning squares, or null

    public TicTacToeGame() {
        reset('X');
    }

    /**
     * Clears the board for a new game. firstTurn is the symbol that plays first.
     */
    public void reset(char firstTurn) {
        Arrays.fill(board, ' ');
        turn = firstTurn;
        winner = ' ';
        winningLine = null;
    }

    /**
     * Tries to put symbol in the given square. Returns false (and changes nothing)
     * if the game is over, it isn't this symbol's turn, or the square is taken.
     */
    public boolean play(char symbol, int cell) {
        if (isOver() || symbol != turn || cell < 0 || cell > 8 || board[cell] != ' ') {
            return false;
        }
        board[cell] = symbol;
        checkWinner();
        turn = (turn == 'X') ? 'O' : 'X';
        return true;
    }

    private void checkWinner() {
        for (int[] line : LINES) {
            char first = board[line[0]];
            if (first != ' ' && first == board[line[1]] && first == board[line[2]]) {
                winner = first;
                winningLine = line.clone();
                return;
            }
        }
    }

    public boolean isDraw() {
        if (winner != ' ') {
            return false;
        }
        for (char c : board) {
            if (c == ' ') {
                return false;
            }
        }
        return true;
    }

    public boolean isOver() {
        return winner != ' ' || isDraw();
    }

    public char getWinner() {
        return winner;
    }

    public int[] getWinningLine() {
        return winningLine;
    }

    public char getTurn() {
        return turn;
    }

    public char[] getBoard() {
        return board.clone();
    }
}
