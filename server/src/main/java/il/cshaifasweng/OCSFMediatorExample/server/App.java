package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

/**
 * Starts the game server. Usage: java -jar server.jar [port]   (default port 3000)
 */
public class App {

    private static final int DEFAULT_PORT = 3000;

    private static SimpleServer server;

    public static void main(String[] args) throws IOException {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Port must be a number, using " + DEFAULT_PORT);
            }
        }

        printAddresses();
        server = new SimpleServer(port);
        server.listen();
    }

    // prints this computer's IPv4 addresses, so the second computer knows what to type as host
    private static void printAddresses() {
        System.out.println("Addresses of this computer (use one of them as the host on another computer):");
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }
                for (InetAddress address : Collections.list(ni.getInetAddresses())) {
                    if (address instanceof Inet4Address) {
                        System.out.println("  " + address.getHostAddress() + "  (" + ni.getDisplayName() + ")");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("  (could not list them - use ipconfig)");
        }
        System.out.println("On the same computer use: localhost");
    }
}
