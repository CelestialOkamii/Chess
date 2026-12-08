package client;

import client.websocket.*;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) {
        String url = "http://localhost:8080";
        try {
            var messaging = new ClientOutput();
            var serverConnection = new ServerConnection();
            var replLoop = new Repl(messaging).run(new Scanner(System.in));
        }
        catch (FriendlyErrorHandler ex) {
            System.out.printf("Your command could not be completed for this reason: %s%n", ex.getMessage());
        }
    }
}