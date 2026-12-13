package client;

import chess.ChessBoard;
import chess.ChessGame;
import chess.ChessPiece;
import chess.ChessPosition;

import java.util.*;

public class DrawBoard {

    ArrayList<String> cols = new ArrayList<>(Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h"));
    ArrayList<String> rows = new ArrayList<>(Arrays.asList("8", "7", "6", "5", "4", "3", "2", "1"));
    Map<ChessPiece.PieceType, String> pieces = new HashMap<>(Map.of(
            ChessPiece.PieceType.KING, "K",
            ChessPiece.PieceType.QUEEN, "Q",
            ChessPiece.PieceType.BISHOP, "B",
            ChessPiece.PieceType.KNIGHT, "N",
            ChessPiece.PieceType.ROOK, "R",
            ChessPiece.PieceType.PAWN, "P"
    ));
    String darkBrown = "\u001B[48;2;112;69;47m";
    String tan = "\u001B[48;2;214;184;137m";
    ArrayList<String> tiles1 = new ArrayList<>(Arrays.asList(darkBrown, tan, darkBrown, tan, darkBrown, tan, darkBrown, tan));
    ArrayList<String> tiles2 = new ArrayList<>(Arrays.asList(tan, darkBrown, tan, darkBrown, tan, darkBrown, tan, darkBrown));
    String border = "\u001B[48;2;36;71;53m";
    String labels = "\u001B[38;2;198;166;107m";
    String highlighted = "\u001B[48;2;145;170;125m";
    String whitePiece = "\u001B[38;2;245;235;221m";
    String blackPiece = "\u001B[38;2;15;15;15m";

    public DrawBoard() {
    }

    public void drawBoard(String color, ChessBoard board) {
        drawBoard(color, board, new ArrayList<>());
    }


    public void drawBoard(String color, ChessBoard board, Collection<ChessPosition> highlights) {
        StringBuilder builder = new StringBuilder();
        int currRow;
        int currCol;
        int rowLabel;
        int colLabel;
        ArrayList<String> currTile1;
        ArrayList<String> currTile2;
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                if (color.equals("black")) {
                    currRow = row;
                    currCol = 9 - col;
                    rowLabel = 9 - row;
                    colLabel = 9 - col;
                    currTile1 = tiles1;
                    currTile2 = tiles2;
                }
                else {
                    currRow = 9 - row;
                    currCol = col;
                    rowLabel = row;
                    colLabel = col;
                    currTile1 = tiles2;
                    currTile2 = tiles1;
                }
                if ((row == 0 || row == 9) && (col == 0 || col == 9)) {
                    builder.append(makeTile(border, labels, " "));
                }
                else if (row == 0 || row == 9) {
                    builder.append(makeTile(border, labels, cols.get(colLabel - 1)));
                }
                else if (col == 0 || col == 9) {
                    builder.append(makeTile(border, labels, rows.get(rowLabel - 1)));
                }
                else {
                    ChessPosition pos = new ChessPosition(currRow, currCol);
                    ArrayList<String> tileColor;
                    String pieceColor;
                    String piece;
                    if (row % 2 == 0) {
                        tileColor = currTile1;
                    }
                    else {
                        tileColor = currTile2;
                    }
                    String background = tileColor.get(currCol - 1);
                    if (highlights.contains(pos)) {
                        background = highlighted;
                    }
                    if (board.getPiece(pos) == null) {
                        builder.append(makeTile(background, labels, " "));
                        continue;
                    }
                    if (board.getPiece(pos).getTeamColor() == ChessGame.TeamColor.WHITE) {
                        pieceColor = whitePiece;
                    }
                    else {
                        pieceColor = blackPiece;
                    }
                    piece = pieces.get(board.getPiece(pos).getPieceType());
                    builder.append(makeTile(background, pieceColor, piece));
                }
            }
            builder.append("\n");
        }
        System.out.println("BOARD COLOR: " + color);
        System.out.print(builder);
    }


    private String makeTile(String tileColor, String pieceColor, String piece) {
        String reset = "\u001B[0m";
        return tileColor + pieceColor + " " + piece + " " + reset;
    }
}
