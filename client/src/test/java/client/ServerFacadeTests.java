package client;

import client.serverRequests.ServerFacade;
import org.junit.jupiter.api.*;
import server.Server;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class ServerFacadeTests {

    private static Server server;
    private static ServerFacade facade;
    private static String authToken;
    private static String gameName = "MyCabbages";


    @BeforeAll
    public static void connect() {
        server = new Server();
        var port = server.run(0);
        facade = new ServerFacade(port);
        System.out.println("Started test HTTP server on " + port);
    }


    @AfterAll
    static void stopServer() {
        server.stop();
    }


    // Clears the database before each test
    @BeforeEach
    void clearDatabase() throws FriendlyException {
        facade.clearDB();
    }


    // Register: Checks that a user can successfully register
    @Test
    void registerUser() throws FriendlyException {
        Map<String, String> result = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        assertNotNull(result.get("authToken"));
        assertEquals("BeeMovieBabe", result.get("username"));
    }


    // Login: Checks that a registered user can successfully log in
    @Test
    void loginUser() throws FriendlyException {
        facade.register("BeeMovieBabe", "#KenWasGaslit", "BarryBBenson@honeyhive.edu");
        Map<String, String> result = facade.login("BeeMovieBabe", "#KenWasGaslit");
        assertNotNull(result.get("authToken"));
    }


    // Logout: Checks that a user can successfully log out
    @Test
    void logoutUser() throws FriendlyException {
        Map<String, String> result = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        authToken = result.get("authToken");
        facade.logout(authToken);
        assertThrows(FriendlyException.class, () -> facade.listGames(authToken));
    }


    // List Games: Checks that the game list is initially empty
    @Test
    void emptyGameList() throws FriendlyException {
        Map<String, String> result = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        assertTrue(facade.listGames(result.get("authToken")).isEmpty());
    }


    // List Games: Checks that the correct number of games are returned
    @Test
    void correctGameList() throws FriendlyException {
        Map<String, String> result = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        authToken = result.get("authToken");
        facade.addGame(authToken, gameName, "white");
        facade.addGame(authToken, "Bingo", "white");
        assertEquals(2, facade.listGames(authToken).size());
    }


    // Create Game: Checks that a game can be created
    @Test
    void addGame() throws FriendlyException {
        Map<String, String> result = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        authToken = result.get("authToken");
        Map<String, Object> game = facade.addGame(authToken, gameName, "white");
        assertNotNull(game.get("gameID"));
    }


    // Get Game: Checks that a game can be retrieved by its name
    @Test
    void getGame() throws FriendlyException {
        Map<String, String> result = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        authToken = result.get("authToken");
        facade.addGame(authToken, gameName, "white");
        Map<String, Object> game = facade.getGame(authToken, gameName);
        assertEquals(gameName, game.get("gameName"));
    }


    // Join Game: Checks that a user can join a game
    @Test
    void joinGame() throws FriendlyException {
        Map<String, String> result = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        authToken = result.get("authToken");
        facade.addGame(authToken, gameName, "white");
        facade.joinGame(authToken, gameName, "white");
        Map<String, Object> game = facade.getGame(authToken, gameName);
        assertEquals("BeeMovieBabe", game.get("whiteUsername"));
    }
}