package client.websocket;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.net.http.HttpClient;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerFacade {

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


    public Map<String, String> register(String username, String password, String email)
            throws FriendlyException {
        String body = """
        {
            "username": %s,
            "password": %s,
            "email": %s"
        }
        """.formatted(username, password, email);
        String response = interpreter.doPost("/POST", "/user", body, "");
        Type registerMap = new TypeToken<Map<String, String>>() {}.getType();
        return gson.fromJson(response, registerMap);
    }


    public Map<String, String> login(String username, String password)
            throws FriendlyException {
        String body = """
        {
            "username": %s,
            "password": %s,
        }
        """.formatted(username, password);
        String response = interpreter.doPost("/POST", "/session", body, "");
        Type loginMap = new TypeToken<Map<String, String>>() {}.getType();
        return gson.fromJson(response, loginMap);
    }


    public void logout(String authToken) throws FriendlyException {
        String body = """
        {
            "authorization": %s
        }
        """.formatted(authToken);
        String response = interpreter.doPost("/DELETE", "/session", body, "");
    }


    public List<Map<String, Object>> listGames(String authToken) throws FriendlyException {
        String response = interpreter.doGet("/GET", "/game", null, "");
        Type gameList = new TypeToken<List<Map<String, Object>>>() {}.getType();
        return gson.fromJson(response, gameList);
    }


    public Map<String, String> addGame(String authToken, String gameName)
            throws FriendlyException {
        String body = """
        {
            "authorization": %s,
            "gameName": %s
        }
        """.formatted(authToken, gameName);
        String response = interpreter.doPost("/POST", "/game", body, authToken);
        Type gameMap = new TypeToken<Map<String, String>>() {}.getType();
        return gson.fromJson(response, gameMap);
    }


    public Map<String, String> getGame(String authToken, String color, String gameID)
            throws FriendlyException {
        Map<String, String> gameDetails = new HashMap<>(Map.of(
                "playerColor", color,
                "gameID", gameID
                ));
        String response = interpreter.doGet("/GET", "/game?gameID=", gameDetails, authToken);
        Type gameMap = new TypeToken<Map<String, String>>() {}.getType();
        return gson.fromJson(response, gameMap);
    }


    //make update games endpoint contain gameid


    public Map<String, String> joinGame(String authToken, int gameID, String color)
            throws FriendlyException {
        String body = """
        {
            "authorization": %s,
            "gameID": %s,
            "playerColor": %s
        }
        """.formatted(authToken, gameID, color);
        String response = interpreter.doPost("/PUT", "/game", body, "");
        Type gameMap = new TypeToken<Map<String, String>>() {}.getType();
        return gson.fromJson(response, gameMap);
    }
}
