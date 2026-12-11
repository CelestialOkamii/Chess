
package websocket.messages;

import chess.ChessGame;
import java.util.Objects;

public class ServerMessage {

    private ServerMessageType serverMessageType;
    private ChessGame game;
    private String errorMessage;
    private String message;

    public enum ServerMessageType {
        LOAD_GAME,
        ERROR,
        NOTIFICATION
    }


    public ServerMessage(ServerMessageType type) {
        this.serverMessageType = type;
    }


    public ServerMessage(ChessGame game) {
        this.serverMessageType = ServerMessageType.LOAD_GAME;
        this.game = game;
    }


    public ServerMessage(ServerMessageType type, String message) {
        this.serverMessageType = type;
        if (type == ServerMessageType.ERROR) {
            this.errorMessage = message;
        } else {
            this.message = message;
        }
    }


    public ServerMessageType getServerMessageType() {
        return this.serverMessageType;
    }


    public ChessGame getGame() {
        return game;
    }


    public String getErrorMessage() {
        return errorMessage;
    }


    public String getMessage() {
        return message;
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServerMessage that)) {
            return false;
        }
        return getServerMessageType() == that.getServerMessageType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getServerMessageType());
    }
}
