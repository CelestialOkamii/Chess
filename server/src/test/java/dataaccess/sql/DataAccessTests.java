package dataaccess.sql;

import dataaccess.*;
import chess.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import services.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class DataAccessTests {
    static DatabaseManager dataAccess;

    static {
        try {
            dataAccess = new DatabaseManager();
        } catch (InputException e) {
            throw new RuntimeException(e);
        }
    }

    static UserAccess userData = dataAccess.getUserData();
    static AuthAccess authData = dataAccess.getAuthData();
    static GameAccess gameData = dataAccess.getGameData();
    static ClearService clear = new ClearService();
    static UserService user = new UserService();
    static GameService game = new GameService();
    static String authToken;
    static int gameId;
    static String gameName = "ConnectFour";
    static String username = "PoorHaymitch";


    // Registers a user, saves their authToken, creates a game, and saves the games gameId
    @BeforeEach
    void addStartValues() throws InputException {
        clear.clearDB(authData, userData, gameData);
        List<String> registerInfo = new ArrayList<>(Arrays.asList(username, "#BoyBeEnThrouGHIt:(", "AlcoholicsUnite@aa.com"));
        Map<String, String> result = user.registerUser(userData, authData, registerInfo);
        authToken = result.get("authToken");
        gameId = Integer.parseInt(game.addGame(gameData, "ConnectFour").get("gameID"));
    }


    // Clear: Checks to see if all data structures in the database are clear
    @Test
    void clearAll() throws InputException {
        addStartValues();
        game.addGame(gameData, "ConnectFour");
        clear.clearDB(authData, userData, gameData);
        assertTrue(userData.getUserMap().isEmpty());
        assertTrue(authData.getAuthMap().isEmpty());
        assertTrue(gameData.getGameList().isEmpty());
    }


    // checks that inputting an authtoken already in use results in an error
    @Test
    void alreadyTakenToken() {
        ArrayList<String> expected = new ArrayList<>(Arrays.asList("403", "Error: You are currently already logged in."));
        try {
            boolean result = authData.addAuthToken("PoorHaymitch", authToken);
            System.out.println(result);
        }
        catch (InputException ex) {
            ArrayList<String> result = new ArrayList<>(Arrays.asList(ex.getErrorCode(), ex.getMessage()));
            assertEquals(expected, result, "Result did not match expected output");
        }
    }


    // checks that already inputted authtokens are stored and can be retrieved
    @Test
    void authTokensKept() {
        try {
            String result = authData.getUsername(authToken);
            assertEquals(username, result, "Result did not match expected output");
        }
        catch (InputException ex) {
            ArrayList<String> result = new ArrayList<>(Arrays.asList(ex.getErrorCode(), ex.getMessage()));
            System.out.println(result);
        }
    }


    // checks that removed authtokens are removed from database
    @Test
    void authRemoved() {
        ArrayList<String> expected = new ArrayList<>(Arrays.asList("401", "Error: You are not logged in, please login to " +
                "make this command."));
        try {
            authData.removeAuthToken(authToken);
            authData.getUsername(authToken);
        }
        catch (InputException ex) {
            ArrayList<String> result = new ArrayList<>(Arrays.asList(ex.getErrorCode(), ex.getMessage()));
            assertEquals(expected, result, "Result did not match expected output");
        }
    }


    // checks that all games made are present in database after insertion
    @Test
    void allGamesPresent() {
        ArrayList<String> gameNames = new ArrayList<>();
        try {
            String gameName2 = game.addGame(gameData, "Sorry").get("gameName");
            String gameName3 = game.addGame(gameData, "Monopoly").get("gameName");
            String gameName4 = game.addGame(gameData, "CardsAgainstHumanity").get("gameName");
            gameNames.add(gameName);
            gameNames.add(gameName2);
            gameNames.add(gameName3);
            gameNames.add(gameName4);
            List<Map<String, Object>> gameList = gameData.getGameList();
            List<Map<String, Object>> expected = new ArrayList<>();
            for (String name : gameNames) {
                expected.add(gameData.getGame(name));
            }
            assertEquals(expected, gameList, "Result did not match expected output");
        }
        catch (InputException ex) {
            ArrayList<String> result = new ArrayList<>(Arrays.asList(ex.getErrorCode(), ex.getMessage()));
            System.out.println(result);
        }
    }


    // checks that a game can be joined
    @Test
    void canJoinGame() {
        try {
            boolean result = gameData.joinGame("BBYGurl", "whiteUsername", gameName);
            assertTrue(result, "Result did not match expected output");
        }
        catch (InputException ex) {
            ArrayList<String> result = new ArrayList<>(Arrays.asList(ex.getErrorCode(), ex.getMessage()));
            System.out.println(result);
        }
    }


    // checks that a game that has been added can be retrieved
    @Test
    void canGetGame() {
        Map<String, Object> expected = new HashMap<>();
        expected.put("gameID", String.valueOf(gameId));
        expected.put("whiteUsername", null);
        expected.put("blackUsername", null);
        expected.put("gameName", "ConnectFour");
        expected.put("game", new ChessGame());
        try {
            Map<String, Object> game = gameData.getGame(gameName);
            assertEquals(expected, game, "Result did not match expected output");
        }
        catch (InputException ex) {
            ArrayList<String> result = new ArrayList<>(Arrays.asList(ex.getErrorCode(), ex.getMessage()));
            System.out.println(result);
        }
    }


    // checks that user info is stores corrected after being inputted
    @Test
    void userInfoCorrect() {
        Map<String, List<String>> expected = new HashMap<>(Map.of(
                "PoorHaymitch", Arrays.asList("#BoyBeEnThrouGHIt:(", "AlcoholicsUnite@aa.com"),
                "BuzzyBoi", Arrays.asList("MyBeeGlassez", "beemovie4ever@obsessedmuch.org"),
                "JoleneBabe", Arrays.asList("DollysGurl", "dollyville@whodis.click")
        ));
        try {
            Map<String, String> auth2 = user.registerUser(userData, authData, Arrays.asList("BuzzyBoi", "MyBeeGlassez",
                    "beemovie4ever@obsessedmuch.org"));
            Map<String, String> auth3 = user.registerUser(userData, authData,Arrays.asList("JoleneBabe", "DollysGurl",
                    "dollyville@whodis.click"));
            user.logoutUser(authData, authToken);
            user.logoutUser(authData, auth2.get("authToken"));
            user.logoutUser(authData, auth3.get("authToken"));
            assertDoesNotThrow(() -> {
                user.loginUser(userData, authData, Arrays.asList("PoorHaymitch", "#BoyBeEnThrouGHIt:("));
            });
            assertDoesNotThrow(() -> {
                user.loginUser(userData, authData, Arrays.asList("BuzzyBoi", "MyBeeGlassez"));
            });
            assertDoesNotThrow(() -> {
                user.loginUser(userData, authData, Arrays.asList("JoleneBabe", "DollysGurl"));
            });

        }
        catch (InputException ex) {
            ArrayList<String> result = new ArrayList<>(Arrays.asList(ex.getErrorCode(), ex.getMessage()));
            System.out.println(result);
        }
    }


}