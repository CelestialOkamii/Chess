package client.serverRequests;

import client.FriendlyException;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.net.http.HttpClient;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerFacade {
    //make it so that auth is in header

    private final HttpClient client;
    private final String serverUrl;
    private final HttpInterpreter interpreter;
    Gson gson = new Gson();

    public ServerFacade(int port) {
        this.client = HttpClient.newHttpClient();
        this.serverUrl = "http://localhost:" + port;
        this.interpreter = new HttpInterpreter(port);
    }


    public ServerFacade() {
        this.client = HttpClient.newHttpClient();
        this.serverUrl = "http://localhost:8080";
        this.interpreter = new HttpInterpreter();
    }


    public String getServerUrl() {
        return serverUrl;
    }


    public void clearDB() throws FriendlyException {
        interpreter.doDelete("/DELETE", "/db", "");
    }


    public Map<String, String> register(String username, String password, String email)
            throws FriendlyException {
        String body = gson.toJson(
                Map.of(
                        "username", username,
                        "password", password,
                        "email", email
                )
        );
        String response = interpreter.doPost("/POST", "/user", body, "");
        Type registerMap = new TypeToken<Map<String, String>>() {}.getType();
        return gson.fromJson(response, registerMap);
    }


    public Map<String, String> login(String username, String password)
            throws FriendlyException {
        String body = gson.toJson(
                Map.of(
                        "username", username,
                        "password", password
                )
        );
        String response = interpreter.doPost("/POST", "/session", body, "");
        Type loginMap = new TypeToken<Map<String, String>>() {}.getType();
        return gson.fromJson(response, loginMap);
    }


    public void logout(String authToken) throws FriendlyException {
        interpreter.doDelete("/DELETE", "/session", authToken);
    }


    public List<Map<String, Object>> listGames(String authToken) throws FriendlyException {
        String response = interpreter.doGet("/GET", "/game", null, authToken);
        Type gameMap = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, List<Map<String, Object>>> result = gson.fromJson(response, gameMap);
        return result.get("games");
    }


    public Map<String, Object> addGame(String authToken, String gameName, String color)
            throws FriendlyException {
        String body = gson.toJson(
                Map.of(
                        "gameName", gameName,
                        "playerColor", color
                )
        );
        String response = interpreter.doPost("/POST", "/game", body, authToken);
        Type gameMap = new TypeToken<Map<String, Object>>() {}.getType();
        return gson.fromJson(response, gameMap);
    }


    public Map<String, Object> getGame(String authToken, String gameName)
            throws FriendlyException {
        Map<String, String> gameDetails = new HashMap<>(Map.of(
                "gameName", gameName
                ));
        String response = interpreter.doGet("/GET", "/game?gameName=", gameDetails, authToken);
        Type gameMap = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, List<Map<String, Object>>> result = gson.fromJson(response, gameMap);
        return result.get("games").getFirst();
    }


    //make update games endpoint contain gameid


    public void joinGame(String authToken, String gameName, String color)
            throws FriendlyException {
        String body = gson.toJson(
                Map.of(
                        "gameName", gameName,
                        "playerColor", color
                )
        );
        interpreter.doPut("/PUT", "/game", body, authToken);
    }
}
