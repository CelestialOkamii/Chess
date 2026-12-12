package handlers;

import dataaccess.*;
import io.javalin.http.Context;
import services.GameService;
import java.util.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class Game {

    AuthAccess authData;
    GameAccess gameData;
    InAndOut inAndOut;
    GameService gameService;

    public Game(AuthAccess authData, GameAccess gameData, InAndOut inAndOut) {
        this.authData = authData;
        this.gameData = gameData;
        this.inAndOut = inAndOut;
        this.gameService = new GameService();
    }


    public Context gameList(Context ctx) throws InputException{
        List<Map<String, Object>> result;
        inAndOut.requestToJava(ctx);
        Context newCtx = inAndOut.authenticate(ctx.header("authorization"), ctx);
        if (newCtx.statusCode() != 200) {
            return newCtx;
        }
        try {
            result = gameService.getGameList(gameData);
        }
        catch (InputException ex) {
            result = Arrays.asList(inAndOut.makeGameErrorMessage(ex.getErrorCode(), ex.getMessage()));
        }
        return inAndOut.getToHTTP(result, ctx);
    }


    public Context addGame(Context ctx) throws InputException {
        Map<String, String> result = new HashMap<>();
        Map<String, String> request = inAndOut.requestToJava(ctx);
        Context newCtx = inAndOut.authenticate(ctx.header("authorization"), ctx);
        if (newCtx.statusCode() != 200) {
            return newCtx;
        }
        if (!request.containsKey("gameName")) {
            result = inAndOut.makeErrorMessage("400", "Error: Please provide the name of the game you " +
                    "wish to make.");
        }
        else {
            try {
                result = gameService.addGame(gameData, request.get("gameName"));
            }
            catch (InputException ex) {
                result = inAndOut.makeErrorMessage(ex.getErrorCode(), ex.getMessage());
            }
        }
        return inAndOut.responseToHTTP(result, ctx);
    }


    public Context updateGame(Context ctx) throws InputException {
        Map<String, String> result = new HashMap<>();
        Map<String, String> request = inAndOut.requestToJava(ctx);
        Context newCtx = inAndOut.authenticate(ctx.header("authorization"), ctx);
        if (newCtx.statusCode() != 200) {
            return newCtx;
        }
        if (!request.containsKey("playerColor") || !request.containsKey("move") || !request.containsKey("gameName") ||
                !request.containsKey("promotionPiece")) {
            result = inAndOut.makeErrorMessage("400", "Error: You have not provided all of the " +
                    "necessary information, please provide the necessary information in the format shown above.");
        }
        else {
            try {
                result = gameService.updateGame(gameData, request.get("playerColor"), request.get("move"),
                        request.get("gameName"), request.get("promotionPiece"));
            }
            catch (InputException ex) {
                result = inAndOut.makeErrorMessage(ex.getErrorCode(), ex.getMessage());
            }
        }
        return inAndOut.responseToHTTP(result, ctx);
    }


    public Context getGame(Context ctx) throws InputException {
        List<Map<String, Object>> finalResult = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        Map<String, String> request = inAndOut.getRequestToJava(ctx);
        Context newCtx = inAndOut.authenticate(ctx.header("authorization"), ctx);
        if (newCtx.statusCode() != 200) {
            return newCtx;
        }
        else {
            try {
                result = gameService.getGame(gameData, request.get("gameName"));
            }
            catch (InputException ex) {
                result = inAndOut.makeGameErrorMessage(ex.getErrorCode(), ex.getMessage());
            }
            finalResult.add(result);
        }
        return inAndOut.getToHTTP(finalResult, ctx);
    }


    public Context joinGame(Context ctx) throws InputException {
        Map<String, String> result = new HashMap<>();
        Map<String, String> request = inAndOut.requestToJava(ctx);
        Context newCtx = inAndOut.authenticate(ctx.header("authorization"), ctx);
        if (newCtx.statusCode() != 200) {
            return newCtx;
        }
        if (!request.containsKey("playerColor") || !(!request.containsKey("gameName") || !request.containsKey("gameID"))) {
            result = inAndOut.makeErrorMessage("400", "Error: You have not provided all of the " +
                    "necessary information, please provide the necessary information in the format shown above.");
        }
        else {
            try {
                Object gameInfo = null;
                if (request.get("gameName") != null) {
                    gameInfo = request.get("gameName");
                }
                else if (request.get("gameID") != null) {
                    gameInfo = request.get("gameID");
                }
                else {
                    throw new InputException("400", "Error: The game information provided is" +
                            "not usable. Please try another name.");
                }
                result = gameService.joinGame(gameData, authData, ctx.header("authorization"),
                        request.get("playerColor"), gameInfo);
            } catch (InputException error) {
                result = inAndOut.makeErrorMessage(error.getErrorCode(), error.getMessage());
            }
        }
        return inAndOut.responseToHTTP(result, ctx);
    }
}
