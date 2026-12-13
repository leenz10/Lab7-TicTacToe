package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;

/**
 * Posted on the EventBus by SimpleClient whenever the server sends a new view of the game.
 */
public class GameUpdateEvent {

    private final GameUpdate update;

    public GameUpdateEvent(GameUpdate update) {
        this.update = update;
    }

    public GameUpdate getUpdate() {
        return update;
    }
}
