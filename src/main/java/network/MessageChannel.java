package network;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;

public abstract class MessageChannel {
    protected final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final BlockingQueue<WsMessage> incomingMessages = new LinkedBlockingQueue<>();

    private final List<MessageChannel> observers = new CopyOnWriteArrayList<>();

    public void send(WsMessage message) {
        try {
            String rawMessage = objectMapper.writeValueAsString(message);
            sendRaw(rawMessage);
            broadcast(rawMessage);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize websocket message", e);
        }
    }

    public WsMessage take() {
        try {
            return incomingMessages.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting for websocket message", e);
        }
    }

    public void addObserver(MessageChannel messageChannel) {
        observers.add(messageChannel);
    }

    public void removeObserver(MessageChannel messageChannel) {
        observers.remove(messageChannel);
    }

    private void broadcast(String rawMessage) {
        for(MessageChannel messageChannel : observers) {
            try {
                messageChannel.sendRaw(rawMessage);
            } catch (Exception e) {
                System.err.println("Failed to send websocket message: " + e.getMessage());
            }
        }
    }

    protected void receiveRaw(String rawMessage) {
        try {
            incomingMessages.add(objectMapper.readValue(rawMessage, WsMessage.class));
        } catch (JsonProcessingException e) {
            incomingMessages.add(WsMessage.disconnect("Invalid message received"));
        }
    }

    protected abstract void sendRaw(String rawMessage);
}
