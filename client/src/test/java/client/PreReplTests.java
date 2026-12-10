package client;

import client.websocket.*;
import org.junit.jupiter.api.*;
import java.io.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class PreReplTests {

    private FakeFacade facade;
    private ClientOutput output;
    private PreloginRepl repl;
    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private PrintStream originalOutput;

    @BeforeEach
    void setup() {
        facade = new FakeFacade();
        output = new ClientOutput();
        repl = new PreloginRepl(facade, output);
        originalOutput = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOutput);
    }

    // Help: Checks that the help command displays the available commands
    @Test
    void helpCommand() {
        repl.eval("-help");
        assertTrue(outputStream.toString().contains("-login"));
        assertTrue(outputStream.toString().contains("-register"));
    }

    // Register: Checks that the register command calls the facade
    @Test
    void registerCommand() {
        System.setIn(new ByteArrayInputStream("-logout\n".getBytes()));
        repl.eval("-register BeeMovieBabe password email");
        assertEquals("BeeMovieBabe", facade.username);
        assertEquals("password", facade.password);
        assertEquals("email", facade.email);
    }

    // Login: Checks that the login command calls the facade
    @Test
    void loginCommand() {
        System.setIn(new ByteArrayInputStream("-logout\n".getBytes()));
        repl.eval("-login BeeMovieBabe password");
        assertEquals("BeeMovieBabe", facade.username);
        assertEquals("password", facade.password);
    }

    // Register: Checks that an incorrect number of arguments produces an error
    @Test
    void wrongRegisterArguments() {
        repl.eval("-register BeeMovieBabe password");
        assertTrue(outputStream.toString().contains("Error:"));
        assertNull(facade.username);
    }

    // Login: Checks that an incorrect number of arguments produces an error
    @Test
    void wrongLoginArguments() {
        repl.eval("-login BeeMovieBabe");
        assertTrue(outputStream.toString().contains("Error:"));
        assertNull(facade.username);
    }

    // Command: Checks that an unknown command produces an error
    @Test
    void invalidCommand() {
        repl.eval("-banana");
        assertTrue(outputStream.toString().contains("unknown command"));
    }

    // Quit: Checks that additional arguments are not accepted
    @Test
    void quitWithArguments() {
        repl.eval("-quit extra");
        assertTrue(outputStream.toString().contains("does not require"));
    }

    // Quit: Checks that the quit command displays the closing message
    @Test
    void quitCommand() {
        System.setIn(new ByteArrayInputStream(new byte[0]));
        repl.eval("-quit");
        assertTrue(outputStream.toString().contains("Successfully exited program"));
    }
}