package services;

import dataaccess.*;
import chess.*;
import java.util.*;
import java.lang.*;

public class GameService {

    public GameService() {
    }

    //Collection will have 2 maps. The first will hold the status and message and the second will hold the game list.
    public List<Map<String, Object>> getGameList(GameAccess gameData) throws InputException{
        return gameData.getGameList();
    }


    public Map<String, String> addGame(GameAccess gameData, String gameName) throws InputException{
        Map<String, String> result = new HashMap<>();
        if (gameName == null) {
            result.put("error", "400");
            result.put("message", "Error: Bad Request");
        }
        else {
            Map<String, Object> game = new HashMap<>();
            game.put("whiteUsername", null);
            game.put("blackUsername", null);
            game.put("gameName", gameName);
            String gameId = gameData.addGame(game);
            result.put("status", "200");
            result.put("gameID", gameId);
        }
        return result;
    }


    public Map<String, String> updateGame(GameAccess gameData, String move, String color, String promotionPiece, int gameID) throws InputException {
        Map<String, String> result = new HashMap<>();
        Map<String, Object> gameDetails = gameData.getGame(gameID);
        ChessGame game = (ChessGame) gameDetails.get("game");
//        if (!game.getTeamTurn().equals(color)) {
//            result.put("error", "403");
//            result.put("message", "Error: It it not your turn yet, please wait for the other player to make a move before " +
//                    "you try again.");
//            return result;
//        }
//        elif ()
        try {
            int startRow = move.charAt(1);
            int startCol = move.charAt(0) - 'a' + 1;
            int endRow = move.charAt(3);
            int endCol = move.charAt(2) - 'a' + 1;
            ChessPosition startPos = new ChessPosition(startRow, startCol);
            ChessPosition endPos = new ChessPosition(endRow, endCol);
            ChessPiece piece = game.getBoard().getPiece(startPos);
            boolean isPromotion = piece.getPieceType() == ChessPiece.PieceType.PAWN &&
                    ((piece.getTeamColor() == ChessGame.TeamColor.WHITE && endPos.getRow() == 8) ||
                            (piece.getTeamColor() == ChessGame.TeamColor.BLACK && endPos.getRow() == 1));
            ChessPiece.PieceType promoPiece = null;
            if (isPromotion && promotionPiece.isBlank()) {
                result.put("error", "400");
                result.put("message", "Error: This move requires you to provide the type of piece you would like to " +
                        "promote your pawn to. You are able to promote your pawn to any of the below mentioned pieces in" +
                        "this format: -m <DESIRED MOVE> <CHOSEN PIECE TO REPLACE PAWN>");
                return result;
            }
            else if (isPromotion) {
                promoPiece = ChessPiece.PieceType.valueOf(promotionPiece.toUpperCase());
            }
            ChessMove endMove = new ChessMove(startPos, endPos, promoPiece);
            game.makeMove(endMove);
            gameDetails.put("game", game);
            gameData.updateGame(gameID, gameDetails);
            result.put("status", "200");
        }
        catch (InvalidMoveException ex) {
            result.put("error", "400");
            result.put("message", ex.getMessage());
        }
        return result;
    }


    public Map<String, Object> getGame(GameAccess gameData, AuthAccess authData, String authToken, String color, int gameID)
    throws InputException {
        Map<String, Object> result = new HashMap<>();
        String username = authData.getUsername(authToken);
        Map<String, Object> game = gameData.getGame(gameID);
        if (!color.equals("WHITE") && !color.equals("BLACK")) {
            result.put("error", "400");
            result.put("message", "Error: Bad request");
            return result;
        }
        else if (color.equals("WHITE")) {
            color = "whiteUsername";
        }
        else {
            color = "blackUsername";
        }
        if (game.get(color) != null) {
            result.put("error", "403");
            result.put("message", "Error: Already taken");
        }
        else {
            gameData.joinGame(username, color, gameID);
            result.put("status", "200");
        }
        return result;
    }


    public Map<String, String> joinGame(GameAccess gameData, AuthAccess authData, String authToken, String color, int gameID) throws InputException {
        Map<String, String> result = new HashMap<>();
        String username = authData.getUsername(authToken);
        Map<String, Object> game = gameData.getGame(gameID);
        if (!color.equals("WHITE") && !color.equals("BLACK")) {
            result.put("error", "400");
            result.put("message", "Error: Bad request");
            return result;
        }
        else if (color.equals("WHITE")) {
            color = "whiteUsername";
        }
        else {
            color = "blackUsername";
        }
        if (game.get(color) != null) {
            result.put("error", "403");
            result.put("message", "Error: Already taken");
        }
        else {
            gameData.joinGame(username, color, gameID);
            result.put("status", "200");
        }
        return result;
    }
}
