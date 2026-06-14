package network;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.concurrent.CountDownLatch;

public class SeaBattleWebSocketClient extends WebSocketClient {
    private final CountDownLatch connected = new CountDownLatch(1);
    private final CountDownLatch roleReceived = new CountDownLatch(1);
    private final MessageChannel channel;

    private final ObjectMapper mapper = new ObjectMapper();

    private String role;

    public SeaBattleWebSocketClient(URI serverUri) {
        super(serverUri);
        this.channel = new MessageChannel() {
            @Override
            protected void sendRaw(String rawMessage) {
                SeaBattleWebSocketClient.this.send(rawMessage);
            }
        };
    }

    public MessageChannel waitForChannel() {
        try {
            connected.await();
            return channel;
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while connecting to server", e);
        }
    }

    public String waitForRole() {
        try {
            roleReceived.await();
            return role;
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while connecting to server", e);
        }
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        connected.countDown();
    }

    @Override
    public void onMessage(String message) {
        if(message.contains("\"type\":\"ROLE\"")) {
            try {
                WsMessage ws = mapper.readValue(message, WsMessage.class);
                if(ws.getType() == WsMessageType.ROLE) {
                    this.role = ws.getText();
                    roleReceived.countDown();
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        channel.receiveRaw(message);
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        channel.receiveRaw("{\"type\":\"DISCONNECT\",\"text\":\"Connection closed\"}");
        connected.countDown();
        roleReceived.countDown();
    }

    @Override
    public void onError(Exception ex) {
        channel.receiveRaw("{\"type\":\"DISCONNECT\",\"text\":\"Connection error\"}");
        connected.countDown();
        roleReceived.countDown();
    }
}
