package client.websocket;

import java.util.*;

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
            Map<String, Object> operationInfo = chooseRoute(command, params);
            if (operationInfo.containsKey("isSuccessful")) {

            }
        } catch (FriendlyException ex) {
            output.giveError(ex);
        }
    }


    private Map<String, Object> chooseRoute(String command, String[] params) {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        if (command.equals("-lo") || command.equals("-logout")) {
            result.put("isSuccessful", String.valueOf(logout()));
        }
        else if (command.equals("-gl") || command.equals("-gamelist")) {
            List<Map<String, Object>> possResult = getGameList();
            if (!possResult.isEmpty()) {
                result.put("isSuccessful", String.valueOf(logout()));
                result.put("games", possResult);
            }
        }
        else if (command.equals("-ag") || command.equals("-addgame")) {
            if (params.length == 1) {
                Map<String, String> gameID = addGame(params[0]);
                result.put("gameID", gameID.get("gameID"));
                result.put("isSuccessful", "true");
            }
            else {
                output.givePreHelp();
                output.incorrectParams("You have either entered more items than your username, password, and email " +
                        "or less. Please follow the format provided in the help menu provided above.");
            }
        }
        else if (command.equals("-jg") || command.equals("-joingame")) {
            if (params.length == 2 ) {
                if (canBeInt(params[0]) && params[1].equals("white") || params[1].equals("black")) {
                    int gameID = Integer.getInteger(params[0]);
                    result.put("isSuccessful", String.valueOf(joinGame(gameID, params[1])));
                }
                else if (!canBeInt(params[0])) {
                    output.givePreHelp();
                    output.incorrectParams("You have not provided a valid game id please try again.");
                }
                else {
                    output.givePreHelp();
                    output.incorrectParams("You have not provided a valid color please try again.");
                }
            }
            else {
                output.givePreHelp();
                output.incorrectParams("You have either entered more items than your username, password, and email " +
                        "or less. Please follow the format provided in the help menu provided above.");
            }
        }
        else if (command.equals("-og") || command.equals("-observegame")) {
            if (params.length == 1 && canBeInt(params[0])) {
                result = observeGame();
            }
        }
        else {
            output.givePostHelp();
            output.incorrectParams("You have either entered more items than your username, password " +
                    "or less. Please follow the format provided in the help menu provided above.");
        }
        return result;
    }


    private boolean canBeInt(String gameID) {
        try {
            int id = Integer.getInteger(gameID);
            return true;
        }
        catch (Exception ex) {
            return false;
        }
    }


    private boolean logout() {
        try {
            facade.logout(authToken);
        }
        catch (FriendlyException ex) {
            output.giveError(ex);
            return false;
        }
        return true;
    }


    private List<Map<String, Object>> getGameList() {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            result = facade.listGames(authToken);
        }
        catch (FriendlyException ex) {
            output.giveError(ex);
        }
        return result;
    }


    private Map<String, String> addGame(String gameName) {

    }


    private Map<String, String> joinGame() {

    }


    private Map<String, String> observeGame() {

    }
}
