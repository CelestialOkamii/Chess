package client;

import client.replLoops.*;
import org.junit.jupiter.api.*;
import java.io.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class PostReplTests {

    private FakeFacade facade;
    private ClientOutput output;
    private PostloginRepl repl;
    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private PrintStream originalOutput;



    @BeforeEach
    void setup() {
        facade = new FakeFacade();
        output = new ClientOutput();
        repl = new PostloginRepl(facade, output, "testToken");
        originalOutput = System.out;
        System.setOut(new PrintStream(outputStream));
    }


    @AfterEach
    void restoreOutput() {
        System.setOut(originalOutput);
    }


    // Help: Checks that the help command displays available commands
    @Test
    void helpCommand() {
        repl.eval("-help");
        assertTrue(outputStream.toString().contains("-gamelist"));
        assertTrue(outputStream.toString().contains("-makegame"));
    }


    // Logout: Checks that the logout command calls the facade
    @Test
    void logoutCommand() {
        repl.eval("-logout");
        assertEquals("testToken", facade.authToken);
    }


    // List Games: Checks that the game list is retrieved
    @Test
    void gameList() {
        repl.eval("-gamelist");
        assertTrue(facade.listGamesCalled);
        assertTrue(outputStream.toString().contains("GAME LIST"));
    }


    // List Games: Checks that an empty game list displays the empty message
    @Test
    void emptyGameList() {
        facade.games.clear();
        repl.eval("-gamelist");
        assertTrue(outputStream.toString().contains("no games to display"));
    }


    // Command: Checks that an unknown command produces an error
    @Test
    void invalidCommand() {
        repl.eval("-banana");
        assertTrue(outputStream.toString().contains("valid command"));
    }


    // Create Game: Checks that a game name starting with a number is rejected
    @Test
    void gameNameStartsWithNumber() {
        repl.eval("-makegame 123Game white");
        assertTrue(outputStream.toString().contains("Game names cannot start with numbers"));
        assertFalse(facade.addGameCalled);
    }


    // Create Game: Checks that an invalid color is rejected
    @Test
    void wrongCreateGameColor() {
        repl.eval("-makegame MyGame green");
        assertTrue(outputStream.toString().contains("Error:"));
        assertFalse(facade.addGameCalled);
    }


    // Join Game: Checks that an invalid color is rejected
    @Test
    void wrongJoinGameColor() {
        repl.eval("-joingame MyGame green");
        assertTrue(outputStream.toString().contains("valid color"));
        assertFalse(facade.joinGameCalled);
    }


    // Observe Game: Checks that an observation request is accepted
    @Test
    void observeGame() {
        Map<String, Object> result = replResult("-observegame 1");
        assertEquals("true", result.get("isSuccessful"));
        assertEquals("1", result.get("gameID"));
        assertEquals(true, result.get("observing"));
    }


    private Map<String, Object> replResult(String command) {
        try {
            var method = PostloginRepl.class.getDeclaredMethod("chooseRoute",
                    String.class, String[].class);
            method.setAccessible(true);
            String[] tokens = command.split("\\s+");
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            return (Map<String, Object>) method.invoke(repl, tokens[0], params);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}