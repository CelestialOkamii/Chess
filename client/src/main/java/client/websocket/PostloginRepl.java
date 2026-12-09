package client.websocket;

import java.util.Arrays;
import java.util.Map;
import java.util.Scanner;

public class PostloginRepl {

    private final ServerFacade facade;
    private final ClientOutput output;
    private boolean isRunning = true;
    private String username;
    private String authToken;

    public PostloginRepl(ServerFacade facade, ClientOutput output, Map<String, String> authInfo) {
        this.facade = facade;
        this.output = output;
        this.username = authInfo.get("username");
        this.authToken = authInfo.get("authToken");
    }

    public void run(Scanner scanner) {
        while (isRunning) {
            String line = scanner.nextLine();
            try {
                eval(line);
            } catch (FriendlyException ex) {
                output.giveError(ex);
            }
        }
        output.closing();
    }

    public void eval(String input) {
        try {
            String[] tokens = input.trim().split("\\s+");
            String command = (tokens.length > 0) ? tokens[0].toLowerCase() : "";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            if (!command.equals("-q") && !command.equals("quit")) {
                Map<String, String> operation = chooseRoute(command, params);

            }
        } catch (FriendlyException ex) {
            output.giveError(ex);
        }
    }


    private Map<String, String> chooseRoute(String command, String[] params) {
        Map<String, String> result = Map.of("isSuccessful", "false");

    }
}
