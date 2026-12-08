package client;

import chess.*;
import client.websocket.FriendlyErrorHandler;

public class ClientMain {
    public static void main(String[] args) {
        String url = "http://localhost:8080";
        try {

        }
        catch (FriendlyErrorHandler ex) {
            System.out.printf("Your command could not be completed for this reason: %s%n", ex.getMessage());
        }
    }
}
