package client.websocket;

import chess.*;

import java.util.*;

public class PostloginRepl {

    private final ServerFacade facade;
    private final ClientOutput output;
    private boolean isRunning = true;
    private String authToken;

    public PostloginRepl(ServerFacade facade, ClientOutput output, Map<String, String> authInfo) {
        this.facade = facade;
        this.output = output;
        this.authToken = authInfo.get("authToken");
    }

    public void run(Scanner scanner) {
        while (isRunning) {
            String line = scanner.nextLine();
            eval(line);
        }
        output.closing();
    }

    public void eval(String input) {
        try {
            String[] tokens = input.trim().split("\\s+");
            String command = (tokens.length > 0) ? tokens[0].toLowerCase() : "";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            Map<String, Object> operationInfo = chooseRoute(command, params);
            if (operationInfo.get("isSuccessful").equals("true")) {
                if (command.equals("-logout")) {
                    isRunning = false;
                }
                else if (!command.equals("-gamelist")) {
                    new GameRepl();//(facade, output, authToken, operationInfo).run(new Scanner(System.in), command);
                }
                else {
                    output.giveGameList((List<Map<String, Object>>) operationInfo.get("games"));
                }
            }
        } catch (FriendlyException ex) {
            output.giveError(ex.getMessage());
        }
    }


    private Map<String, Object> chooseRoute(String command, String[] params) throws FriendlyException {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        if (command.equals("-logout")) {
            // -l
            result.put("isSuccessful", String.valueOf(logout()));
        }
        else if (command.equals("-gamelist")) {
            //  -gl
            List<Map<String, Object>> possResult = getGameList();
            if (!possResult.isEmpty()) {
                result.put("isSuccessful", "true");
                result.put("games", possResult);
            }
        }
        else if (command.equals("-makegame")) {
            // -mg gameName color
            if (params.length == 2 && (params[1].equals("white") || params[1].equals("black"))) {
                Map<String, Object> gameID = addGame(params[0], params[1]);
                result.put("gameID", gameID.get("gameID"));
                result.put("playerColor", params[1]);
                result.put("isSuccessful", "true");
                new DrawBoard(output).drawBoard(params[1], new ChessGame().getBoard());
            }
            else {
                output.giveError("You have either entered more items than your username, password, and email " +
                        "or less. Please follow the format provided in the help menu provided above.");
            }
        }
        else if (command.equals("-joingame")) {
            // -jg gameID color
            if (params.length == 2 ) {
                if (params[1].equals("white") || params[1].equals("black")) {
                    int gameID = Integer.getInteger((String) getGame(params[0]).get("gameID"));
                    result.put("gameID", gameID);
                    result.put("isSuccessful", String.valueOf(joinGame(params[0], params[1])));
                    result.put("playerColor", params[1]);
                    new DrawBoard(output).drawBoard(params[1], new ChessGame().getBoard());
                }
                else {
                    output.giveError("You have not provided a valid color please try again.");
                }
            }
            else {
                output.giveError("You have either entered more items than your username, password, and email " +
                        "or less. Please follow the format provided in the help menu provided above.");
            }
        }
        else if (command.equals("-observegame")) {
            // -og gameID
            if (params.length == 1) {
                result.put("gameID", params[0]);
                result.put("isSuccessful", "true");
                result.put("playerColor", "white");
                result.put("observing", true);
                new DrawBoard(output).drawBoard("white", new ChessGame().getBoard());
            }
        }
        else {
            output.giveError("You have either entered more items than your username, password " +
                    "or less. Please follow the format provided in the help menu provided above.");
        }
        if (result.get("isSuccessful").equals("true")) {
            output.successfulOperation(command);
        }
        return result;
    }


    private boolean logout() {
        try {
            facade.logout(authToken);
        }
        catch (FriendlyException ex) {
            output.giveError(ex.getMessage());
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
            output.giveError(ex.getMessage());
        }
        return result;
    }


    private Map<String, Object> getGame(String gameName) {
        Map<String, Object> result = new HashMap<>();
        try {
            result = facade.getGame(authToken, gameName);
        }
        catch (FriendlyException ex) {
            output.giveError(ex.getMessage());
        }
        return result;
    }


    private Map<String, Object> addGame(String gameName, String color) {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        try {
            result = facade.addGame(authToken, gameName);
            facade.joinGame(authToken, gameName, color);
            result.put("isSuccessful", "true");
        }
        catch (FriendlyException ex) {
            output.giveError(ex.getMessage());
        }
        return result;
    }


    private Map<String, Object> joinGame(String gameName, String color) {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        try {

            result = facade.joinGame(authToken, gameName, color);
            result.put("isSuccessful", "true");
        }
        catch (FriendlyException ex) {
            output.giveError(ex.getMessage());
        }
        return result;
    }
}
