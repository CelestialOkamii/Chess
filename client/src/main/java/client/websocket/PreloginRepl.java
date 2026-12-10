package client.websocket;

import java.util.*;

public class PreloginRepl {
    private final ServerFacade facade;
    private final ClientOutput output;
    private boolean isRunning = true;

    public PreloginRepl(ServerFacade facade, ClientOutput output) {
        this.facade = facade;
        this.output = output;
    }

    public void run(Scanner scanner) {
        output.opening();
        while (isRunning) {
            System.out.println("\u001B[38;2;190;190;190m<Logged Out>\u001B[0m");
            String line = scanner.nextLine();
            eval(line);
        }
        output.closing();
    }

    public void eval(String input) {
        String[] tokens = input.trim().split("\\s+");
        String command = (tokens.length > 0) ? tokens[0].toLowerCase() : "";
        String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
        if (!command.equals("-q") && !command.equals("quit")) {
            Map<String, String> operation = chooseRoute(command, params);
            if (operation.containsKey("authToken")) {
                new PostloginRepl(facade, output, operation).run(new Scanner(System.in));
            }
        }
        else {
            isRunning = false;
        }
    }


    private Map<String, String> chooseRoute(String command, String[] params) {
        Map<String, String> result = new HashMap<>(Map.of("isSuccessful", "false"));
        try {
            if (command.equals("-r") || command.equals("-register")) {
                if (params.length == 3) {
                    Map<String, String> authInfo = facade.register(params[0], params[1], params[2]);
                    return authInfo;
                }
                else {
                    output.giveError("You have either entered more items than your username, password, and email " +
                            "or less. Please follow the format provided in the help menu provided above.");
                }
            }
            else if (command.equals("-l") || command.equals("-login")) {
                if (params.length == 2) {
                    Map<String, String> authInfo = facade.login(params[0], params[1]);
                    return authInfo;
                }
                else {
                    output.giveError("You have either entered more items than your username, password " +
                            "or less. Please follow the format provided in the help menu provided above.");
                }
            }
            else {
                output.giveError("You have given an unknown command. Please give a command from the options above.");
            }
            output.successfulOperation(command);
        }
        catch (FriendlyException ex) {
            output.giveError(ex.getMessage());
        }
        return result;
    }
}