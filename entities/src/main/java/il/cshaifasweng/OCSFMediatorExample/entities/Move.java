package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * Sent from a client to the server when the player clicks a square.
 * The squares are numbered 0-8, row by row (0 1 2 / 3 4 5 / 6 7 8).
 */
public class Move implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int cell;

    public Move(int cell) {
        this.cell = cell;
    }

    public int getCell() {
        return cell;
    }
}
