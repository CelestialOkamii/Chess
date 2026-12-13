package client.replLoops;

import client.serverRequests.*;
import client.*;
import chess.*;
import java.util.*;
import client.websocket.WebSocketCommunicator;
import websocket.commands.UserGameCommand;
import websocket.messages.ServerMessage;

public class GameRepl {

    private final ServerFacade facade;
    private final ClientOutput output;
    private WebSocketCommunicator communicator;
    private boolean isRunning = true;
    private String authToken;
    private String gameID;
    private String color;
    private boolean isPlayer = true;
    private Scanner scanner;
    private ChessGame currentGame;
    private volatile boolean gameLoaded = false;
    private boolean hasLeftGame = false;
    private boolean waitingForInput = false;
    private final Object consoleLock = new Object();


    public GameRepl(ServerFacade facade, ClientOutput output, String authToken, Map<String, Object> gameInfo) {
        this.facade = facade;
        this.output = output;
        this.authToken = authToken;
        this.gameID = String.valueOf(gameInfo.get("gameID"));
        this.color = (String) gameInfo.get("playerColor");
        if (gameInfo.containsKey("observing")) {
            this.isPlayer = false;
        }
    }


    public void run(Scanner scanner) {
        this.scanner = scanner;
        try {
            communicator = new WebSocketCommunicator(facade.getServerUrl(), this::handleServerMessage);
            communicator.connect();
            UserGameCommand command = new UserGameCommand(UserGameCommand.CommandType.CONNECT, authToken, Integer.parseInt(gameID)
            );
            communicator.send(command);
        } catch (Exception ex) {
            System.out.println("Could not connect to game: " + ex.getMessage());
            return;
        }
        output.giveGameHelp();
        while (isRunning && !gameLoaded) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        while (isRunning) {
            synchronized (consoleLock) {
                waitingForInput = true;
                printPrompt();
            }
            String line = scanner.nextLine();
            synchronized (consoleLock) {
                waitingForInput = false;
            }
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
            chooseRoute(command, params);
        } catch (FriendlyException ex) {
            output.giveError("game", ex.getMessage());
        }
    }


    private Map<String, Object> chooseRoute(String command, String[] params) throws FriendlyException {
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
                output.giveError("game", "Error: Please provide a starting and ending position.");
            }
        }
        else if (command.equals("-showmoves")) {
            if (params.length == 1) {
                result.put("isSuccessful", String.valueOf(showMoves(params[0])));
            }
            else {
                output.giveError("game", "Error: Please provide a valid piece position.");
            }
        }
        else if (command.equals("-leave")) {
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
                output.giveError("game", "Error: Observers cannot resign from a game.");
            }
        }
        else {
            output.giveError("game", "Error: You have not provided a valid command. Please choose one of the commands provided above.");
        }
        if (result.get("isSuccessful").equals("true")) {
            output.successfulOperation(command);
        }
        return result;
    }


    private void handleServerMessage(ServerMessage message) {
        synchronized (consoleLock) {
            if (message.getServerMessageType().toString().equals("LOAD_GAME")) {
                currentGame = message.getGame();
                System.out.println();
                redrawBoard();
                gameLoaded = true;
            } else if (message.getServerMessageType().toString().equals("ERROR")) {
                System.out.println();
                System.out.println(message.getErrorMessage());
            } else if (message.getServerMessageType().toString().equals("NOTIFICATION")) {
                System.out.println();
                System.out.println(message.getMessage());
            }
            if (waitingForInput && isRunning) {
                printPrompt();
            }
        }
    }


    private void printPrompt() {
        System.out.print("\u001B[38;2;190;190;190m<In Game>\u001B[0m");
    }


    private boolean redrawBoard() {
        if (currentGame == null) {
            return false;
        }
        synchronized (consoleLock) {
            System.out.println();
            new DrawBoard().drawBoard(color, currentGame.getBoard());
        }
        return true;
    }


    private boolean makeMove(String[] params) {
        if (!isPlayer) {
            output.giveError("game", "Error: Observers cannot make moves.");
            return false;
        }
        try {
            String start = params[0].toLowerCase();
            String end = params[1].toLowerCase();
            int startCol = start.charAt(0) - 'a' + 1;
            int startRow = start.charAt(1) - '0';
            int endCol = end.charAt(0) - 'a' + 1;
            int endRow = end.charAt(1) - '0';
            ChessPosition startPosition = new ChessPosition(startRow, startCol);
            ChessPosition endPosition = new ChessPosition(endRow, endCol);
            ChessPiece.PieceType promotionPiece = null;
            if (params.length == 3) {
                promotionPiece = ChessPiece.PieceType.valueOf(params[2].toUpperCase());
            }
            ChessMove move = new ChessMove(startPosition, endPosition, promotionPiece);
            UserGameCommand command = new UserGameCommand(UserGameCommand.CommandType.MAKE_MOVE, authToken,
                    Integer.parseInt(gameID), move);
            communicator.send(command);
            return true;
        } catch (Exception ex) {
            output.giveError("game", "Invalid move format. Example: -move e2 e4");
            return false;
        }
    }


    private boolean showMoves(String position) {
        try {
            position = position.toLowerCase();
            int col = position.charAt(0) - 'a' + 1;
            int row = position.charAt(1) - '0';
            if (!position.matches("[a-h][1-8]")) {
                output.giveError("game", "Error: Invalid position. Example: -showmoves e2");
                return false;
            }
            ChessPosition chessPosition = new ChessPosition(row, col);
            ChessPiece piece = currentGame.getBoard().getPiece(chessPosition);
            if (piece == null) {
                output.giveError("game", "Error: There is no piece at that position.");
                return false;
            }
            Collection<ChessMove> moves = currentGame.validMoves(chessPosition);
            ArrayList<ChessPosition> highlights = new ArrayList<>();
            highlights.add(chessPosition);
            for (ChessMove move : moves) {
                highlights.add(move.getEndPosition());
            }
            new DrawBoard().drawBoard(color, currentGame.getBoard(), highlights);
            return true;
        } catch (Exception ex) {
            output.giveError("game", "Error: Could not display legal moves.");
            return false;
        }
    }


    private boolean leaveGame() {
        UserGameCommand command = new UserGameCommand(
                UserGameCommand.CommandType.LEAVE,
                authToken,
                Integer.parseInt(gameID)
        );
        communicator.send(command);
        communicator.disconnect();
        hasLeftGame = true;
        isRunning = false;
        return true;
    }


    private boolean resign() throws FriendlyException {
        System.out.print("Are you sure you want to resign? (yes/no): ");
        String answer = scanner.nextLine().trim().toLowerCase();
        if (!answer.equals("yes") && !answer.equals("y")) {
            System.out.println("Resignation cancelled.");
            return false;
        }
        UserGameCommand command = new UserGameCommand(
                UserGameCommand.CommandType.RESIGN,
                authToken,
                Integer.parseInt(gameID)
        );
        communicator.send(command);
        return true;
    }
}