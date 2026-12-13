package client.websocket;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import websocket.commands.UserGameCommand;
import websocket.messages.ServerMessage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

public class WebSocketCommunicator implements WebSocket.Listener {

    private WebSocket webSocket;
    private final Gson gson = new GsonBuilder().enableComplexMapKeySerialization().create();
    private final StringBuilder messageBuffer = new StringBuilder();
    private final Consumer<ServerMessage> messageHandler;
    private final String serverUrl;

    public WebSocketCommunicator(String serverUrl, Consumer<ServerMessage> messageHandler) {
        this.serverUrl = serverUrl;
        this.messageHandler = messageHandler;
    }


    public void connect() throws Exception {
        String wsUrl = serverUrl.replaceFirst("^http", "ws") + "/ws";
        webSocket = HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(URI.create(wsUrl), this)
                .join();
    }


    public void send(UserGameCommand command) {
        if (webSocket == null) {
            throw new IllegalStateException("WebSocket is not connected.");
        }
        String message = gson.toJson(command);
        System.out.println("SENDING TO SERVER: " + message);
        webSocket.sendText(message, true).whenComplete((result, error) -> {
            if (error != null) {
                System.out.println("WebSocket send failed: " + error.getMessage());
            }
        });
    }


    public void disconnect() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Leaving game");
            webSocket = null;
        }
    }



    @Override
    public void onOpen(WebSocket webSocket) {
        WebSocket.Listener.super.onOpen(webSocket);
        webSocket.request(1);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        messageBuffer.append(data);

        if (!last) {
            webSocket.request(1);
            return null;
        }

        try {
            String messageData = messageBuffer.toString();
            messageBuffer.setLength(0);
            System.out.println("RAW SERVER MESSAGE: " + messageData);
            ServerMessage message = gson.fromJson(messageData, ServerMessage.class);
            messageHandler.accept(message);
        }
        catch (Exception ex) {
            System.out.println("Error processing server message: " + ex.getMessage());
            messageBuffer.setLength(0);
        }
        finally {
            webSocket.request(1);
        }
        return null;
    }


    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        System.out.println("WEBSOCKET ERROR: " + error.getMessage());
        error.printStackTrace();
    }


    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        System.out.println("WEBSOCKET CLOSED: " + statusCode + " " + reason);
        return null;
    }



}