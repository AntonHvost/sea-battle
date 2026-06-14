package network;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.concurrent.CountDownLatch;

public class SeaBattleWebSocketServer extends WebSocketServer {
    private final CountDownLatch connected = new CountDownLatch(1);
    private WebSocket connection;
    private MessageChannel channel;

    public SeaBattleWebSocketServer(int port) {
        super(new InetSocketAddress(port));
    }

    public MessageChannel waitForChannel() {
        try {
            connected.await();
            return channel;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting for player", e);
        }
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        if(this.connection == null) {
            this.connection = conn;
            this.channel = new MessageChannel() {
                @Override
                protected void sendRaw(String rawMessage) {
                    connection.send(rawMessage);
                }
            };
            connection.send("{\"type\":\"ROLE\",\"text\":\"PLAYER\"}");
        } else {
            WebSocket observerConnection = conn;
            MessageChannel observerChannel = new MessageChannel() {
                @Override
                protected void sendRaw(String rawMessage) {
                    if(observerConnection.isOpen()) {
                        observerConnection.send(rawMessage);
                    }
                }
            };
                channel.addObserver(observerChannel);
                observerConnection.send("{\"type\":\"ROLE\",\"text\":\"OBSERVER\"}");

                //channel.receiveRaw("{\"type\":\"OBSERVER_JOINED\"}");


        }
        connected.countDown();
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        if (channel != null) {
            if(connection == conn) {
                channel.receiveRaw("{\"type\":\"DISCONNECT\",\"text\":\"Connection closed\"}");
                connected.countDown();
            } else {
                channel.removeObserver(channel);
            }
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        channel.receiveRaw(message);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        if (channel != null) {
            System.out.println(ex.getMessage());
            channel.receiveRaw("{\"type\":\"DISCONNECT\",\"text\":\"Connection error\"}");
        }
    }

    @Override
    public void onStart() {
    }
}
