package services;

import dataaccess.*;
import chess.*;
import java.util.*;
import java.lang.*;

public class GameService {

    public GameService() {
    }

    //Collection will have 2 maps. The first will hold the status and message and the second will hold the game list.
    public List<Map<String, Object>> getGameList(GameAccess gameData) throws InputException{
        return gameData.getGameList();
    }


    public Map<String, String> addGame(GameAccess gameData, String gameName) throws InputException{
        Map<String, String> result = new HashMap<>();
        if (gameName == null) {
            result.put("error", "400");
            result.put("message", "Error: You have not provided a name for the game you wish to make. Please follow the " +
                    "format shown above to make a game.");
        }
        else {
            Map<String, Object> game = new HashMap<>();
            game.put("whiteUsername", null);
            game.put("blackUsername", null);
            game.put("gameName", gameName);
            String gameID = gameData.addGame(game);
            result.put("status", "200");
            result.put("gameID", gameID);
        }
        return result;
    }


    public Map<String, Object> getGame(GameAccess gameData, String gameName)
    throws InputException {
        return gameData.getGame(gameName);
    }


    public Map<String, String> joinGame(GameAccess gameData, AuthAccess authData, String authToken, String color, Object
            gameInfo) throws InputException {
        Map<String, String> result = new HashMap<>();
        String username = authData.getUsername(authToken);
        Map<String, Object> game = gameData.getGame(gameInfo);
        if (!color.equalsIgnoreCase("white") && !color.equalsIgnoreCase("black")) {
            result.put("error", "400");
            result.put("message", "Error: The color you provided is not an option. Please choose white or black.");
            return result;
        }
        else if (color.equalsIgnoreCase("white")) {
            color = "whiteUsername";
        }
        else {
            color = "blackUsername";
        }
        if (game.get(color) != null) {
            result.put("error", "403");
            result.put("message", "Error: This color is already taken, please choose another if you wish to join.");
        }
        else {
            gameData.joinGame(username, color, gameInfo);
            result.put("status", "200");
        }
        return result;
    }
}
