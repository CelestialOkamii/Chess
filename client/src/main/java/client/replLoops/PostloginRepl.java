package client.replLoops;

import chess.*;
import client.ClientOutput;
import client.FriendlyException;
import client.serverRequests.ServerFacade;
import java.util.*;

public class PostloginRepl {

    private final ServerFacade facade;
    private final ClientOutput output;
    private Scanner scanner;
    private boolean isRunning = true;
    private String authToken;

    public PostloginRepl(ServerFacade facade, ClientOutput output, String authToken) {
        this.facade = facade;
        this.output = output;
        this.authToken = authToken;
    }

    public void run(Scanner scanner) {
        this.scanner = scanner;
        output.givePostHelp();
        while (isRunning) {
            System.out.print("\u001B[38;2;190;190;190m<Logged In>\u001B[0m");
            String line = scanner.nextLine();
            eval(line);
        }
    }

    public void eval(String input) {
        try {
            if (input.trim().isEmpty()) {
                return;
            }
            String[] tokens = input.trim().split("\\s+");
            String command = (tokens.length > 0) ? tokens[0].toLowerCase() : "";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            Map<String, Object> operationInfo = chooseRoute(command, params);
            if (operationInfo.get("isSuccessful").equals("true")) {
                if (command.equals("-logout")) {
                    isRunning = false;
                }
                else if (!command.equals("-gamelist")) {
                    new GameRepl(facade, output, authToken, operationInfo).run(scanner);
                }
                else if (!operationInfo.containsKey("isEmpty")) {
                    output.giveGameList((List<Map<String, Object>>) operationInfo.get("games"));
                }
            }
        } catch (FriendlyException ex) {
            output.giveError("post", ex.getMessage());
        }
    }


    private Map<String, Object> chooseRoute(String command, String[] params) throws FriendlyException {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        if (command.equals("-help")) {
            output.givePostHelp();
        }
        else if (command.equals("-logout")) {
            // -l
            result.put("isSuccessful", String.valueOf(logout()));
        }
        else if (command.equals("-gamelist")) {
            //  -gl
            List<Map<String, Object>> possResult = getGameList();
            result.put("isSuccessful", "true");
            if (!possResult.isEmpty()) {
                result.put("games", possResult);
            }
            else {
                result.put("isEmpty", "There are currently no games to display.\n");
            }
        }
        else if (command.equals("-makegame")) {
            // -mg gameName color
            if (params.length == 2 && (params[1].equals("white") || params[1].equals("black"))) {
                if (startsWithInt(params[0]) || !params[0].matches("[a-zA-Z0-9]*")) {
                    output.giveError("post", "Error: Game names cannot start with numbers or contain special " +
                            "characters. Please choose another name.");
                }
                else {
                    Map<String, Object> gameID = addGame(params[0], params[1]);
                    result.put("gameID", gameID.get("gameID"));
                    result.put("playerColor", params[1]);
                    result.put("isSuccessful", "true");
                    System.out.println("Game ID: " + gameID);
                }
            }
            else {
                output.giveError("post", "Error: You have entered this command incorrectly. " +
                        "Please follow the format provided in the help menu provided above.");
            }
        }
        else if (command.equals("-joingame")) {
            // -jg gameName color
            if (params.length == 2 ) {
                if (params[1].equals("white") || params[1].equals("black")) {
                    if (startsWithInt(params[0]) || !params[0].matches("[a-zA-Z0-9]*")) {
                        output.giveError("post", "Error: Game names cannot start with numbers or contain special " +
                                "characters, please provide a different game to join.");
                    }
                    Map<String, Object> game =  getGame(params[0]);
                    if (game.containsKey("isSuccessful")) {
                        result = game;
                    }
                    else {
                        int gameID = Integer.parseInt((String) game.get("gameID"));
                        result.put("gameID", gameID);
                        joinGame(params[0], params[1]);
                        result.put("isSuccessful", "true");
                        result.put("playerColor", params[1]);
                        System.out.println("Game ID: " + gameID);
                    }
                }
                else {
                    output.giveError("post", "Error: You have not provided a valid color please try again.");
                }
            }
            else {
                output.giveError("post", "Error: You have entered this command incorrectly. " +
                        "Please follow the format provided in the help menu provided above.");
            }
        }
        else if (command.equals("-observe")) {
            // -observe gameName
            if (params.length == 1) {
                Map<String, Object> game = getGame(params[0]);
                if (game.containsKey("isSuccessful")) {
                    output.giveError("post", "Error: The game you have chosen does not exist.");
                }
                else {
                    result.put("gameID", game.get("gameID"));
                    result.put("isSuccessful", "true");
                    result.put("playerColor", "white");
                    result.put("observing", true);
                }
            }
            else {
                output.giveError("post", "Error: Please provide a game name to observe.");
            }
        }
        else {
            output.giveError("post", "Error: You have not provided a valid command. Please choose one of the commands provided above.");
        }
        if (result.get("isSuccessful").equals("true")) {
            output.successfulOperation(command);
            if (result.containsKey("isEmpty")) {
                System.out.print((String) result.get("isEmpty"));
            }
        }
        return result;
    }


    private boolean startsWithInt(String gameName) {
        try {
            Integer.parseInt(String.valueOf(gameName.charAt(0)));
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
            output.giveError("post", ex.getMessage());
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
            output.giveError("post", ex.getMessage());
        }
        return result;
    }


    private Map<String, Object> getGame(String gameName) {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        try {
            result = facade.getGame(authToken, gameName);
        }
        catch (FriendlyException ex) {
            output.giveError("post", ex.getMessage());
        }
        return result;
    }


    private Map<String, Object> addGame(String gameName, String color) {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        try {
            result = facade.addGame(authToken, gameName, color);
            facade.joinGame(authToken, gameName, color);
            result.put("isSuccessful", "true");
        }
        catch (FriendlyException ex) {
            output.giveError("post", ex.getMessage());
        }
        return result;
    }


    private Map<String, Object> joinGame(String gameName, String color) {
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        try {
            facade.joinGame(authToken, gameName, color);
            result.put("isSuccessful", "true");
        }
        catch (FriendlyException ex) {
            output.giveError("post", ex.getMessage());
        }
        return result;
    }
}
