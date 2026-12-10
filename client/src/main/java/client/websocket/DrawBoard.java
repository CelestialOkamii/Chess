package client.websocket;

import chess.ChessBoard;
import chess.ChessGame;
import chess.ChessPiece;
import chess.ChessPosition;

import java.util.*;

public class DrawBoard {

    ClientOutput output;
    ArrayList<String> whiteCols = new ArrayList<>(Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h"));
    ArrayList<String> whiteRows = new ArrayList<>(Arrays.asList("8", "7", "6", "5", "4", "3", "2", "1"));
    ArrayList<String> blackCols = new ArrayList<>(whiteCols);
    ArrayList<String> blackRows = new ArrayList<>(whiteRows);
    Map<ChessPiece.PieceType, String> whitePieces = new HashMap<>(Map.of(
            ChessPiece.PieceType.KING, "K",
            ChessPiece.PieceType.QUEEN, "Q",
            ChessPiece.PieceType.BISHOP, "B",
            ChessPiece.PieceType.KNIGHT, "N",
            ChessPiece.PieceType.ROOK, "R",
            ChessPiece.PieceType.PAWN, "P"
    ));
    Map<ChessPiece.PieceType, String> blackPieces = new HashMap<>(Map.of(
            ChessPiece.PieceType.KING, "K",
            ChessPiece.PieceType.QUEEN, "Q",
            ChessPiece.PieceType.BISHOP, "B",
            ChessPiece.PieceType.KNIGHT, "N",
            ChessPiece.PieceType.ROOK, "R",
            ChessPiece.PieceType.PAWN, "P"
    ));
    ArrayList<String> tiles1;
    ArrayList<String> tiles2;
    String darkBrown = "\u001B[48;2;112;69;47m";
    String tan = "\u001B[48;2;214;184;137m";
    String border = "\u001B[48;2;36;71;53m";
    String labels = "\u001B[38;2;198;166;107m";
    String whitePiece = "\u001B[38;2;245;235;221m";
    String blackPiece = "\u001B[38;2;15;15;15m";

    public DrawBoard(ClientOutput output) {
        this.output = output;
        setUpBlack();
        setUpTiles();
    }


    private void setUpBlack() {
        Collections.reverse(blackCols);
        Collections.reverse(blackRows);
    }


    private void setUpTiles() {
        tiles1 = new ArrayList<>(Arrays.asList(tan, darkBrown, tan, darkBrown, tan, darkBrown, tan, darkBrown));
        tiles2 = new ArrayList<>(Arrays.asList(darkBrown, tan, darkBrown, tan, darkBrown, tan, darkBrown, tan));
    }


    public void drawBoard(String color, ChessBoard board) {
        StringBuilder builder = new StringBuilder();
        ArrayList<String> rows;
        ArrayList<String> cols;
        if (color.equals("white")) {
            rows = whiteRows;
            cols = whiteCols;
        }
        else {
            rows = blackRows;
            cols = blackCols;
        }
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                if ((row == 0 || row == 9) && (col == 0 || col == 9)) {
                    builder.append(makeTile(border, labels, " "));
                }
                else if (row == 0 || row == 9) {
                    builder.append(makeTile(border, labels, cols.get(col - 1)));
                }
                else if (col == 0 || col == 9) {
                    builder.append(makeTile(border, labels, rows.get(row - 1)));
                }
                else {
                    ChessPosition pos = new ChessPosition(row, col);
                    boolean hasPiece = true;
                    ArrayList<String> tileColor;
                    String pieceColor;
                    String piece;
                    if (row % 2 == 0) {
                        tileColor = tiles1;
                    }
                    else {
                        tileColor = tiles2;
                    }
                    if (board.getPiece(pos) == null) {
                        hasPiece = false;
                    }
                    if (hasPiece && board.getPiece(pos).getTeamColor() == ChessGame.TeamColor.WHITE) {
                        pieceColor = whitePiece;
                        piece = whitePieces.get(board.getPiece(pos).getPieceType());
                    }
                    else if (hasPiece) {
                        pieceColor = blackPiece;
                        piece = blackPieces.get(board.getPiece(pos).getPieceType());
                    }
                    else {
                        builder.append(makeTile(tileColor.get(col - 1), labels, " "));
                        continue;
                    }
                    builder.append(makeTile(tileColor.get(col - 1), pieceColor, piece));
                }
            }
            builder.append("\n");
        }
        System.out.print(builder);
    }


    private String makeTile(String tileColor, String pieceColor, String piece) {
        String reset = "\u001B[0m";
        return tileColor + pieceColor + " " + piece + " " + reset;
    }
}
