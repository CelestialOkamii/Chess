
package websocket;

import chess.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dataaccess.*;
import io.javalin.websocket.*;
import websocket.commands.UserGameCommand;
import websocket.messages.ServerMessage;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketHandler {

    private final AuthAccess authData;
    private final GameAccess gameData;
    private final WebSocketSessions sessions;
    private final Gson gson = new GsonBuilder().enableComplexMapKeySerialization().create();
    private final Map<String, Integer> clientGames = new ConcurrentHashMap<>();
    private final Map<String, String> clientUsers = new ConcurrentHashMap<>();

    public WebSocketHandler(AuthAccess authData, GameAccess gameData) {
        this.authData = authData;
        this.gameData = gameData;
        this.sessions = new WebSocketSessions();
    }


    public void configure(WsConfig ws) {
        ws.onMessage(this::onMessage);
        ws.onClose(ctx -> removeClient(ctx));
    }


    private void onMessage(WsMessageContext ctx) {
        try {
            UserGameCommand command = gson.fromJson(
                    ctx.message(), UserGameCommand.class);
            if (command == null || command.getCommandType() == null) {
                sendError(ctx, "Error: You have not provided a valid command. Please choose one of the commands provided above.");
                return;
            }
            System.out.println("Received command: " + command.getCommandType());
            switch (command.getCommandType()) {
                case CONNECT -> connect(ctx, command);
                case MAKE_MOVE -> makeMove(ctx, command);
                case LEAVE -> leave(ctx, command);
                case RESIGN -> resign(ctx, command);
            }
        } catch (Exception ex) {
            sendError(ctx, ex.getMessage() == null
                    ? "Error: You have not provided a valid command. Please choose one of the commands provided above." : ex.getMessage());
        }
    }


    private void connect(WsContext ctx, UserGameCommand command)
            throws InputException {
        String username = authData.getUsername(command.getAuthToken());
        if (username == null) {
            sendError(ctx, "Error: You have not made an account, please register before making more commands.");
            return;
        }
        Map<String, Object> details = gameData.getGame(String.valueOf(command.getGameID()));
        String white = (String) details.get("whiteUsername");
        String black = (String) details.get("blackUsername");
        if (!username.equals(white) && !username.equals(black)) {
            //observers
        }
        ChessGame game = (ChessGame) details.get("game");
        sessions.addSession(command.getGameID(), ctx);
        clientGames.put(ctx.sessionId(), command.getGameID());
        clientUsers.put(ctx.sessionId(), username);
        ctx.send(gson.toJson(new ServerMessage(game)));
    }


    private void makeMove(WsContext ctx, UserGameCommand command)
            throws InputException {
        Integer gameID = clientGames.get(ctx.sessionId());
        String username = clientUsers.get(ctx.sessionId());
        System.out.println("CONNECTED SESSION: " + ctx.sessionId());
        System.out.println("CONNECTED USER: " + username);
        System.out.println("CONNECTED GAME: " + gameID);
        if (gameID == null || !gameID.equals(command.getGameID())) {
            sendError(ctx, "Error: You are not connected to this game.");
            return;
        }
        Map<String, Object> details = gameData.getGame(String.valueOf(gameID));
        String white = (String) details.get("whiteUsername");
        String black = (String) details.get("blackUsername");
        ChessGame game = (ChessGame) details.get("game");
        ChessGame.TeamColor playerColor;
        System.out.println("Processing move...");
        System.out.println("Move: " + command.getMove());
        System.out.println("Username: " + username);
        System.out.println("White: " + white);
        System.out.println("Black: " + black);
        System.out.println("Current turn: " + game.getTeamTurn());
        System.out.println("Game over: " + game.isGameOver());



        if (username.equals(white)) {
            playerColor = ChessGame.TeamColor.WHITE;
        }
        else if (username.equals(black)) {
            playerColor = ChessGame.TeamColor.BLACK;
        }
        else {
            sendError(ctx, "Observers cannot make moves.");
            return;
        }
        ChessPiece piece = game.getBoard().getPiece(command.getMove().getStartPosition());

        System.out.println("Piece: " + piece);
        System.out.println("Piece color: " + (piece == null ? null : piece.getTeamColor()));

        if (piece == null || piece.getTeamColor() != playerColor) {
            sendError(ctx, "Error: You cannot move that piece.");
            return;
        }
        if (game.isGameOver()) {
            sendError(ctx, "Error: This game is already over.");
            return;
        }
        if (username.equals(white)) {
            if (game.getTeamTurn() != ChessGame.TeamColor.WHITE) {
                sendError(ctx, "Error: It is not your turn.");
                return;
            }
        } else if (username.equals(black)) {
            if (game.getTeamTurn() != ChessGame.TeamColor.BLACK) {
                sendError(ctx, "Error: It is not your turn.");
                return;
            }
        } else {
            sendError(ctx, "Error: Observers cannot make moves.");
            return;
        }
        try {
            game.makeMove(command.getMove());
            System.out.println("game.makeMove() succeeded");

            ChessGame.TeamColor nextTurn = game.getTeamTurn();

            System.out.println("Next turn: " + nextTurn);
            System.out.println("Is in check: " + game.isInCheck(nextTurn));
            System.out.println("Is checkmate: " + game.isInCheckmate(nextTurn));
            System.out.println("Is stalemate: " + game.isInStalemate(nextTurn));
            System.out.println("Game over: " + game.isGameOver());
        } catch (InvalidMoveException ex) {
            System.out.println("Move failed: " + ex.getMessage());
            ex.printStackTrace();
            sendError(ctx, ex.getMessage());
            return;
        }
        System.out.println("Move completed.");
        System.out.println("Next turn: " + game.getTeamTurn());
        ChessGame.TeamColor nextTurn = game.getTeamTurn();
        String notification = null;
        if (game.isInCheckmate(nextTurn)) {
            game.setGameOver();
            System.out.println("in checkmate");
            notification = "Checkmate! " + nextTurn + " has lost.";
        }
        else if (game.isInStalemate(nextTurn)) {
            game.setGameOver();
            System.out.println("in stalemate");
            notification = "Stalemate! The game is a draw.";
        }
        else if (game.isInCheck(nextTurn)) {
            System.out.println("is in check");
            notification = nextTurn + " is in check!";
        }
        System.out.println("MOVE SESSION: " + ctx.sessionId());
        System.out.println("MOVE USER: " + username);
        System.out.println("MOVE GAME: " + gameID);
        System.out.println("WHITE: " + white);
        System.out.println("BLACK: " + black);
        System.out.println("TURN: " + game.getTeamTurn());
        details.put("game", game);
        gameData.updateGame(String.valueOf(gameID), details);
        System.out.println("Game saved.");
        Map<String, Object> updatedDetails =
                gameData.getGame(String.valueOf(gameID));

        ChessGame updatedGame = (ChessGame) updatedDetails.get("game");


        System.out.println("Game saved: " + gameData.updateGame(String.valueOf(gameID), details));

        Map<String, Object> savedDetails = gameData.getGame(String.valueOf(gameID));
        ChessGame savedGame = (ChessGame) savedDetails.get("game");

        System.out.println("Saved turn: " + savedGame.getTeamTurn());
        System.out.println("Saved game over: " + savedGame.isGameOver());
        System.out.println("Saved turn: " + updatedGame.getTeamTurn());
        System.out.println("Saved game over: " + updatedGame.isGameOver());
        ServerMessage response = new ServerMessage(game);
        sessions.broadcast(gameID, gson.toJson(response));
        if (notification != null) {
            sessions.broadcast(gameID, gson.toJson(new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION, notification)));
        }
    }


    private void leave(WsContext ctx, UserGameCommand command) throws InputException {
        Integer gameID = clientGames.get(ctx.sessionId());
        String username = clientUsers.get(ctx.sessionId());
        if (gameID == null || username == null) {
            sendError(ctx, "Error: You are not connected to a game.");
            return;
        }
        Map<String, Object> details = gameData.getGame(String.valueOf(gameID));
        String white = (String) details.get("whiteUsername");
        String black = (String) details.get("blackUsername");
        if (username.equals(white)) {
            gameData.leaveGame(username, "whiteUsername", String.valueOf(gameID));
        }
        else if (username.equals(black)) {
            gameData.leaveGame(username, "blackUsername", String.valueOf(gameID));
        }
        sessions.removeSession(gameID, ctx);
        clientGames.remove(ctx.sessionId());
        clientUsers.remove(ctx.sessionId());
        sessions.broadcast(gameID, gson.toJson(new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION,
                        username + " has left the game.")));
    }


    private void resign(WsContext ctx, UserGameCommand command) throws InputException {
        Integer gameID = clientGames.get(ctx.sessionId());
        String username = clientUsers.get(ctx.sessionId());
        if (gameID == null || username == null || !gameID.equals(command.getGameID())) {
            sendError(ctx, "Error: You are not connected to this game.");
            return;
        }
        Map<String, Object> details = gameData.getGame(String.valueOf(gameID));
        String white = (String) details.get("whiteUsername");
        String black = (String) details.get("blackUsername");
        if (!username.equals(white) && !username.equals(black)) {
            sendError(ctx, "Error: Observers cannot resign.");
            return;
        }
        ChessGame game = (ChessGame) details.get("game");
        System.out.print("in resign");
        if (game.isGameOver()) {
            System.out.println(game.isGameOver());
            sendError(ctx, "Error: This game is already over.");
            return;
        }
        game.setGameOver();
        details.put("game", game);
        gameData.updateGame(String.valueOf(gameID), details);
        sessions.broadcast(gameID, gson.toJson(new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION,
                        username + " has resigned. The game is over.")));
    }


    private void removeClient(WsContext ctx) {
        Integer gameID = clientGames.remove(ctx.sessionId());
        if (gameID != null) {
            sessions.removeSession(gameID, ctx);
        }
        clientUsers.remove(ctx.sessionId());
    }


    private void sendError(WsContext ctx, String message) {
        ctx.send(gson.toJson(new ServerMessage(ServerMessage.ServerMessageType.ERROR, message)));
    }
}