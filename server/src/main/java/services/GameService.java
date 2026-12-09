package services;

import dataaccess.*;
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
            result.put("message", "Error: Bad Request");
        }
        else {
            Map<String, Object> game = new HashMap<>();
            game.put("whiteUsername", null);
            game.put("blackUsername", null);
            game.put("gameName", gameName);
            String gameId = gameData.addGame(game);
            result.put("status", "200");
            result.put("gameID", gameId);
        }
        return result;
    }


    public Map<String, String> updateGame(GameAccess gameData, String color, int gameID) throws InputException {
        Map<String, String> result = new HashMap<>();

    }


    public Map<String, Object> getGame(GameAccess gameData, AuthAccess authData, String authToken, String color, int gameID)
    throws InputException {
        Map<String, Object> result = new HashMap<>();
        String username = authData.getUsername(authToken);
        Map<String, Object> game = gameData.getGame(gameID);
        if (!color.equals("WHITE") && !color.equals("BLACK")) {
            result.put("error", "400");
            result.put("message", "Error: Bad request");
            return result;
        }
        else if (color.equals("WHITE")) {
            color = "whiteUsername";
        }
        else {
            color = "blackUsername";
        }
        if (game.get(color) != null) {
            result.put("error", "403");
            result.put("message", "Error: Already taken");
        }
        else {
            gameData.joinGame(username, color, gameID);
            result.put("status", "200");
        }
        return result;
    }


    public Map<String, String> joinGame(GameAccess gameData, AuthAccess authData, String authToken, String color, int gameID) throws InputException {
        Map<String, String> result = new HashMap<>();
        String username = authData.getUsername(authToken);
        Map<String, Object> game = gameData.getGame(gameID);
        if (!color.equals("WHITE") && !color.equals("BLACK")) {
            result.put("error", "400");
            result.put("message", "Error: Bad request");
            return result;
        }
        else if (color.equals("WHITE")) {
            color = "whiteUsername";
        }
        else {
            color = "blackUsername";
        }
        if (game.get(color) != null) {
            result.put("error", "403");
            result.put("message", "Error: Already taken");
        }
        else {
            gameData.joinGame(username, color, gameID);
            result.put("status", "200");
        }
        return result;
    }
}
