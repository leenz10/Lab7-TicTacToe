package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameUpdate;

/**
 * The connection to the server. Whatever arrives is published on the EventBus,
 * so the screens never talk to the network code directly (publisher/subscriber).
 */
public class SimpleClient extends AbstractClient {

    private static SimpleClient client = null;

    // true when we close the connection ourselves, so it isn't reported as "lost"
    private volatile boolean closingOnPurpose = false;

    private SimpleClient(String host, int port) {
        super(host, port);
    }

    /**
     * Creates the single client with the host and port the user typed on the connection screen.
     */
    public static SimpleClient createClient(String host, int port) {
        client = new SimpleClient(host, port);
        return client;
    }

    public static SimpleClient getClient() {
        return client;
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        if (msg instanceof GameUpdate) {
            EventBus.getDefault().post(new GameUpdateEvent((GameUpdate) msg));
        } else {
            System.out.println(msg);
        }
    }

    /**
     * Tells the server we're leaving, then closes the connection.
     */
    public void leave() {
        closingOnPurpose = true;
        try {
            if (isConnected()) {
                sendToServer("remove client");
                closeConnection();
            }
        } catch (Exception e) {
            // we're closing anyway
        }
    }

    @Override
    protected void connectionClosed() {
        if (!closingOnPurpose) {
            EventBus.getDefault().post(new ConnectionLostEvent());
        }
    }

    @Override
    protected void connectionException(Exception exception) {
        if (!closingOnPurpose) {
            EventBus.getDefault().post(new ConnectionLostEvent());
        }
    }
}
