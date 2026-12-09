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
        inAndOut.requestToJava(ctx);
        Context newCtx = inAndOut.authenticate(ctx.header("authorization"), ctx);
        if (newCtx.statusCode() != 200) {
            return newCtx;
        }
        List<Map<String, Object>> result = gameService.getGameList(gameData);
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
            result = inAndOut.makeErrorMessage("400", "Error: Did not provide game name");
        }
        else {
            result = gameService.addGame(gameData, request.get("gameName"));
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
        if (!request.containsKey("playerColor") || !request.containsKey("gameID")) {
            result = inAndOut.makeErrorMessage("400", "Error: Did not provide game id");
        }
        else {
            result = gameService.updateGame(gameData, request.get("playerColor"), request.get("move"), Integer.parseInt(request.get("gameID")));
        }
        return inAndOut.responseToHTTP(result, ctx);
    }


    public Context getGame(Context ctx) throws InputException {
        List<Map<String, Object>> finalResult = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        Map<String, String> request = inAndOut.requestToJava(ctx);
        Context newCtx = inAndOut.authenticate(ctx.header("authorization"), ctx);
        if (newCtx.statusCode() != 200) {
            return newCtx;
        }
        if (!request.containsKey("playerColor") || !request.containsKey("gameID")) {
            result.putAll(inAndOut.makeErrorMessage("400", "Error: Did not provide game id"));
            finalResult.add(result);
        }
        else {
            result = gameService.getGame(gameData, authData, ctx.header("authorization"),
                    request.get("playerColor"), Integer.parseInt(request.get("gameID")));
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
        if (!request.containsKey("playerColor") || !request.containsKey("gameID")) {
            result = inAndOut.makeErrorMessage("400", "Error: Bad request");
        }
        else {
            try {
                result = gameService.joinGame(gameData, authData, ctx.header("authorization"),
                        request.get("playerColor"), Integer.parseInt(request.get("gameID")));
            } catch (InputException error) {
                result = inAndOut.makeErrorMessage(error.getErrorCode(), error.getMessage());
            }
        }
        return inAndOut.responseToHTTP(result, ctx);
    }
}
