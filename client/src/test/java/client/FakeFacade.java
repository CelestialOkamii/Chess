package client;

import client.serverRequests.ServerFacade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FakeFacade extends ServerFacade {

    String username;
    String password;
    String email;
    String authToken;
    boolean listGamesCalled;
    boolean addGameCalled;
    boolean joinGameCalled;
    List<Map<String, Object>> games = new ArrayList<>(List.of(
            Map.of("gameName", "My Cabbages!",
                    "whiteUsername", "BeeMovieBabe",
                    "blackUsername", "BarryBBenson")
    ));

    FakeFacade() {
        super(0);
    }

    @Override
    public Map<String, String> register(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        return Map.of("username", username, "authToken", "testToken");
    }

    @Override
    public Map<String, String> login(String username, String password) {
        this.username = username;
        this.password = password;
        return Map.of("username", username, "authToken", "testToken");
    }

    @Override
    public void logout(String authToken) {
        this.authToken = authToken;
    }

    @Override
    public List<Map<String, Object>> listGames(String authToken) {
        listGamesCalled = true;
        return games;
    }

    @Override
    public Map<String, Object> addGame(String authToken, String gameName, String color) {
        addGameCalled = true;
        return Map.of("gameID", "1", "gameName", gameName);
    }

    @Override
    public Map<String, Object> getGame(String authToken, String gameName) {
        return Map.of("gameID", "1", "gameName", gameName);
    }

    @Override
    public void joinGame(String authToken, String gameName, String color) {
        joinGameCalled = true;
    }
}