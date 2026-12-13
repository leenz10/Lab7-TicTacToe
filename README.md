# Tic-Tac-Toe (OCSF + EventBus)

Two-player tic-tac-toe over the network, built on the OCSF Mediator Example.

## Structure
1. **entities** - objects shared by client and server: `Move` (a click on a square) and `GameUpdate` (the board as one player sees it).
2. **server** - `SimpleServer` (OCSF) keeps the single game, gives out X/O and the first turn at random, checks every move and sends each player an updated view. The rules are in `TicTacToeGame`.
3. **client** - JavaFX. `SimpleClient` (OCSF) publishes every `GameUpdate` on the EventBus; `GameController` subscribes and redraws the board. `ConnectController` is the first screen where you enter the server host and port.

## Running from the jars (folder `jars`)
Java 17 or newer is needed.

1. Server: `java -jar server.jar 3000` (the port is optional, default 3000). It prints "server is listening on port 3000" and this computer's IP addresses.
2. Client (twice, one per player): `java -jar client.jar`, then enter the host and port and press Connect.
   - Same computer: host `localhost`.
   - Two computers: host = the IPv4 address the server printed (or from `ipconfig`), same port. Both computers must be on the same network (a phone hotspot works best; the campus Wi-Fi may block it), and the firewall may have to allow Java.

## Building
1. `mvn clean install` in the parent folder (this project).
2. Server from the IDE: `exec:java` in the server module. Client: `javafx:run` in the client module.
3. Jars: after `mvn clean install` they are `server/target/server-0.0.1-SNAPSHOT-jar-with-dependencies.jar` and `client/target/client-0.0.1-SNAPSHOT.jar`.
