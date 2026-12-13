package websocket;

import io.javalin.websocket.WsContext;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketSessions {

    private final Map<Integer, Map<String, WsContext>> sessions = new ConcurrentHashMap<>();

    public void addSession(Integer gameID, WsContext session) {
        sessions.putIfAbsent(gameID, new ConcurrentHashMap<>());
        sessions.get(gameID).put(session.sessionId(), session);
    }


    public void removeSession(Integer gameID, WsContext session) {
        Map<String, WsContext> gameSessions = sessions.get(gameID);
        if (gameSessions != null) {
            gameSessions.remove(session.sessionId());

            if (gameSessions.isEmpty()) {
                sessions.remove(gameID);
            }
        }
    }


    public void broadcast(Integer gameID, String message) {
        Map<String, WsContext> gameSessions = sessions.get(gameID);
        if (gameSessions != null) {
            for (WsContext session : gameSessions.values()) {
                session.send(message);
            }
        }
    }


    public void broadcastExcept(Integer gameID, String excludedSessionID, String message) {
        Map<String, WsContext> gameSessions = sessions.get(gameID);
        if (gameSessions != null) {
            for (Map.Entry<String, WsContext> entry : gameSessions.entrySet()) {
                if (!entry.getKey().equals(excludedSessionID)) {
                    entry.getValue().send(message);
                }
            }
        }
    }
}