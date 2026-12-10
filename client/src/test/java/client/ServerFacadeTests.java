package client;

import client.websocket.*;
import org.junit.jupiter.api.*;
import server.Server;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class ServerFacadeTests {

    private static Server server;
    private static ServerFacade facade;
    private static String authToken;
    private static String gameName = "My Cabbages!";

    @BeforeAll
    public static void init() {
        server = new Server();
        var port = server.run(0);
        facade = new ServerFacade(port);
        System.out.println("Started test HTTP server on " + port);
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }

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

    // Login: Checks that a registered user can log in
    @Test
    void loginUser() throws FriendlyException {
        facade.register("BeeMovieBabe", "#KenWasGaslit", "BarryBBenson@honeyhive.edu");
        Map<String, String> result = facade.login("BeeMovieBabe", "#KenWasGaslit");
        assertNotNull(result.get("authToken"));
    }

    // Logout: Checks that a user can log out
    @Test
    void logoutUser() throws FriendlyException {
        Map<String, String> register = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        facade.logout(register.get("authToken"));
        assertThrows(FriendlyException.class, () -> facade.listGames(register.get("authToken")));
    }

    // List Games: Checks that the game list is initially empty
    @Test
    void emptyGameList() throws FriendlyException {
        Map<String, String> register = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        assertTrue(facade.listGames(register.get("authToken")).isEmpty());
    }

    // Create Game: Checks that a game can be created
    @Test
    void addGame() throws FriendlyException {
        Map<String, String> register = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        Map<String, Object> result = facade.addGame(register.get("authToken"), gameName, "white");
        assertNotNull(result.get("gameID"));
    }

    // Get Game: Checks that a game can be retrieved by its name
    @Test
    void getGame() throws FriendlyException {
        Map<String, String> register = facade.register("BeeMovieBabe", "#KenWasGaslit",
                "BarryBBenson@honeyhive.edu");
        String token = register.get("authToken");
        facade.addGame(token, gameName, "black");
        Map<String, Object> result = facade.getGame(token, gameName);
        assertEquals(gameName, result.get("gameName"));
    }


}