package client.replLoops;

import client.serverRequests.*;
import client.*;
import chess.*;
import java.util.*;

public class GameRepl {

    private final ServerFacade facade;
    private final ClientOutput output;
    private boolean isRunning = true;
    private String authToken;
    private String gameID;
    private String color;
    private boolean isPlayer = true;
    private Scanner scanner;
    private ChessGame currentGame;
    private boolean hasLeftGame = false;


    public GameRepl(ServerFacade facade, ClientOutput output, String authToken, Map<String, Object> gameInfo) {
        this.facade = facade;
        this.output = output;
        this.authToken = authToken;
        this.gameID = (String) gameInfo.get("gameID");
        this.color = (String) gameInfo.get("playerColor");
        if (gameInfo.containsKey("observing")) {
            this.isPlayer = false;
        }
    }

    public void run(Scanner scanner) {
        this.scanner = scanner;
        output.givePostHelp();
        while (isRunning) {
            System.out.print("\u001B[38;2;190;190;190m<In Game>\u001B[0m");
            String line = scanner.nextLine();
            eval(line);
        }
    }

    public void eval(String input) {
        try {
            if (input.trim().isEmpty()) {
                return;
            }
            String[] tokens = input.trim().split("\\s+");
            String command = (tokens.length > 0) ? tokens[0].toLowerCase() : "";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            Map<String, Object> operationInfo = chooseRoute(command, params);
            if (operationInfo.get("isSuccessful").equals("true")) {
                if (command.equals("-logout")) {
                    isRunning = false;
                }
                else if (!command.equals("-gamelist")) {
                    new GameRepl();//(facade, output, authToken, operationInfo).run(new Scanner(System.in), command);
                }
                else if (!operationInfo.containsKey("isEmpty")) {
                    output.giveGameList((List<Map<String, Object>>) operationInfo.get("games"));
                }
            }
        } catch (FriendlyException ex) {
            output.giveError("post", ex.getMessage());
        }
    }


    private Map<String, Object> chooseRoute(String command, String[] params) throws FriendlyException {
        //help, leave game and if playing resign/forfeit the game, highlight legal moves, make move, redraw board
        //-help, -redraw, -leavegame, -showmoves, -move
        //game object is returned in json
        //check promotion piece here, update after checking move
        // make sure that update game checks for valid promotion pieces, that move is in format letter number
        // letter number and if message mentions them not giving a promotion piece show them the piece types they can choose from
        Map<String, Object> result = new HashMap<>(Map.of("isSuccessful", "false"));
        if (command.equals("-help")) {
            output.giveGameHelp();
            result.put("isSuccessful", "true");
        }
        else if (command.equals("-redraw")) {
            result.put("isSuccessful", String.valueOf(redrawBoard()));
        }
        else if (command.equals("-move")) {
            if (params.length == 2 || params.length == 3) {
                result.put("isSuccessful", String.valueOf(makeMove(params)));
            }
            else {
                output.giveError("game", "Please provide a starting and ending position.");
            }
        }
        else if (command.equals("-showmoves")) {
            if (params.length == 1) {
                result.put("isSuccessful", String.valueOf(showMoves(params[0])));
            }
            else {
                output.giveError("game", "Please provide a valid piece position.");
            }
        }
        else if (command.equals("-leavegame")) {
            result.put("isSuccessful", String.valueOf(leaveGame()));
            if (result.get("isSuccessful").equals("true")) {
                isRunning = false;
            }
        }
        else if (command.equals("-resign")) {
            if (isPlayer) {
                result.put("isSuccessful", String.valueOf(resign()));
            }
            else {
                output.giveError("game", "Observers cannot resign from a game.");
            }
        }
        else {
            output.giveError("game", "Invalid command. Type -help to see available commands.");
        }
        if (result.get("isSuccessful").equals("true")) {
            output.successfulOperation(command);
        }
        return result;
    }


    private boolean startsWithInt(String gameName) {
        try {
            Integer.parseInt(String.valueOf(gameName.charAt(0)));
            return true;
        }
        catch (Exception ex) {
            return false;
        }
    }


    private boolean redrawBoard() {
        if (currentGame == null) {
            return false;
        }

        new DrawBoard().drawBoard(color, currentGame.getBoard());
        return true;
    }


    private boolean makeMove(String[] params) throws FriendlyException {
        // Convert params[0] into the starting ChessPosition
        // Convert params[1] into the ending ChessPosition
        // If params.length == 3, validate the promotion piece
        // Create a ChessMove
        // Send a MAKE_MOVE message through WebSocketCommunicator
        // Wait for LOAD_GAME or ERROR from the server asynchronously
        // Update currentGame when LOAD_GAME arrives
        return true;
    }


    private boolean showMoves(String position) {
        // Convert the supplied position into a ChessPosition
        // Get the piece at that position
        // If there is no piece, display an error
        // Call currentGame.validMoves(position)
        // Collect the selected position and all legal destination positions
        // Pass those positions to DrawBoard
        return true;
    }

    private boolean leaveGame() throws FriendlyException {
        // Send LEAVE through WebSocketCommunicator
        // Disconnect the WebSocket
        // Return true so the REPL transitions back to post-login
        return true;
    }


    private boolean resign() throws FriendlyException {
        System.out.print("Are you sure you want to resign? (yes/no): ");
        String answer = scanner.nextLine().trim().toLowerCase();

        if (!answer.equals("yes") && !answer.equals("y")) {
            System.out.println("Resignation cancelled.");
            return false;
        }

        // Send RESIGN through WebSocketCommunicator
        // Keep the WebSocket connection open
        // Receive the server notification that the player resigned
        return true;
    }
}