package client.websocket;

import java.util.*;

public class PreloginRepl {
    private final ServerFacade facade;
    private final ClientOutput output;
    private boolean isRunning = true;
    String authToken;

    public PreloginRepl(ServerFacade facade, ClientOutput output) {
        this.facade = facade;
        this.output = output;
    }

    public void run(Scanner scanner) {
        output.opening();
        while (isRunning) {
            System.out.print("\u001B[38;2;190;190;190m<Logged Out>\u001B[0m");
            String line = scanner.nextLine();
            eval(line);
        }
        output.closing();
    }

    public void eval(String input) {
        if (input.trim().isEmpty()) {
            return;
        }
        String[] tokens = input.trim().split("\\s+");
        String command = (tokens.length > 0) ? tokens[0].toLowerCase() : "";
        String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
        Map<String, String> operation = chooseRoute(command, params);
        if (!command.equals("-quit")) {
            if (operation.containsKey("authToken")) {
                new PostloginRepl(facade, output, authToken).run(new Scanner(System.in));
            }
        }
        else {
            isRunning = false;
        }
    }


    private Map<String, String> chooseRoute(String command, String[] params) {
        Map<String, String> result = new HashMap<>(Map.of("isSuccessful", "false"));
        try {
            if (command.equals("-help")) {
                output.givePreHelp();
            }
            else if (command.equals("-register")) {
                if (params.length == 3) {
                    Map<String, String> authInfo = facade.register(params[0], params[1], params[2]);
                    authToken = authInfo.get("authToken");
                    return authInfo;
                }
                else {
                    output.giveError("pre", "Error: You have either entered more items than your username, password, " +
                            "and email or less. Please follow the format provided in the help menu provided above.");
                    return result;
                }
            }
            else if (command.equals("-login")) {
                if (params.length == 2) {
                    Map<String, String> authInfo = facade.login(params[0], params[1]);
                    authToken = authInfo.get("authToken");
                    return authInfo;
                }
                else {
                    output.giveError("pre", "Error: You have not provided all of the " +
                    "necessary information, please provide the necessary information in the format shown above.");
                    return result;
                }
            }
            else if (command.equals("-quit")) {
                if (params.length > 0) {
                    output.giveError("pre", "Error: This command does not require any additional information. " +
                            "Please enter the command as it is shown above to confirm that you wish to quit.");
                    return result;
                }
                else if (authToken == null) {
                    output.giveError("pre", "Error: You have not logged in. Please register or login if you have " +
                            "already made an account.");
                    return result;
                }
                facade.logout(authToken);
            }
            else {
                output.giveError("pre", "Error: You have given an unknown command. Please give a command from " +
                        "the options above.");
                return result;
            }
            output.successfulOperation(command);
        }
        catch (FriendlyException ex) {
            output.giveError("pre", ex.getMessage());
        }
        return result;
    }
}