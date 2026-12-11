package services;

import dataaccess.*;
import chess.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
            result.put("message", "Error: You have not provided a name for the game you wish to make. Please follow the " +
                    "format shown above to make a game.");
        }
        else {
            Map<String, Object> game = new HashMap<>();
            game.put("whiteUsername", null);
            game.put("blackUsername", null);
            game.put("gameName", gameName);
            String gameID = gameData.addGame(game);
            result.put("status", "200");
            result.put("gameID", gameID);
        }
        return result;
    }


    public Map<String, Object> getGame(GameAccess gameData, String gameName)
    throws InputException {
        return gameData.getGame(gameName);
    }


        public Map<String, String> updateGame(GameAccess gameData, String move, String color, String gameName, String promotionPiece) throws InputException {
        Map<String, String> result = new HashMap<>();
        Map<String, Object> gameDetails = gameData.getGame(gameName);
        ChessGame game = (ChessGame) gameDetails.get("game");
            if (!game.getTeamTurn().toString().equalsIgnoreCase(color)) {
                result.put("error", "403");
                result.put("message", "Error: It it not your turn yet, please wait for the other player to make a move before " +
                        "you try again.");
                return result;
            }
        try {
            int startRow = move.charAt(1) - '0';
            int startCol = move.charAt(0) - 'a' + 1;
            int endRow = move.charAt(3) - '0';
            int endCol = move.charAt(2) - 'a' + 1;
            ChessPosition startPos = new ChessPosition(startRow, startCol);
            ChessPosition endPos = new ChessPosition(endRow, endCol);
            ChessPiece piece = game.getBoard().getPiece(startPos);
            boolean isPromotion = piece.getPieceType() == ChessPiece.PieceType.PAWN &&
                    ((piece.getTeamColor() == ChessGame.TeamColor.WHITE && endPos.getRow() == 8) ||
                            (piece.getTeamColor() == ChessGame.TeamColor.BLACK && endPos.getRow() == 1));
            ChessPiece.PieceType promoPiece = null;
            if (isPromotion && promotionPiece.isBlank() || promotionPiece == null) {
                result.put("error", "400");
                result.put("message", "Error: This move requires you to provide the type of piece you would like to " +
                        "promote your pawn to. You are able to promote your pawn to any of the below mentioned pieces in" +
                        "this format: -move <DESIRED MOVE> <CHOSEN PIECE TO REPLACE PAWN>");
                return result;
            }
            else if (isPromotion) {
                promoPiece = ChessPiece.PieceType.valueOf(promotionPiece.toUpperCase());
            }
            ChessMove endMove = new ChessMove(startPos, endPos, promoPiece);
            game.makeMove(endMove);
            gameDetails.put("game", game);
            gameData.updateGame(gameName, gameDetails);
            result.put("status", "200");
            result.put("game", toJson(game));
        }
        catch (InvalidMoveException ex) {
            result.put("error", "400");
            result.put("message", ex.getMessage());
        }
        return result;
    }


    public Map<String, String> joinGame(GameAccess gameData, AuthAccess authData, String authToken, String color, Object
            gameInfo) throws InputException {
        Map<String, String> result = new HashMap<>();
        String username = authData.getUsername(authToken);
        Map<String, Object> game = gameData.getGame(gameInfo);
        if (!color.equalsIgnoreCase("white") && !color.equalsIgnoreCase("black")) {
            result.put("error", "400");
            result.put("message", "Error: The color you provided is not an option. Please choose white or black.");
            return result;
        }
        else if (color.equalsIgnoreCase("white")) {
            color = "whiteUsername";
        }
        else {
            color = "blackUsername";
        }
        if (game.get(color) != null) {
            result.put("error", "403");
            result.put("message", "Error: This color is already taken, please choose another if you wish to join.");
        }
        else {
            gameData.joinGame(username, color, gameInfo);
            result.put("status", "200");
        }
        return result;
    }


    private String toJson(ChessGame game) {
        Gson gson = new GsonBuilder()
                .enableComplexMapKeySerialization()
                .create();
        return gson.toJson(game);
    }
}
