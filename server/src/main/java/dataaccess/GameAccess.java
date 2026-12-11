package dataaccess;

import dataaccess.*;
import io.javalin.http.Context;
import services.GameService;
import java.util.*;

public interface GameAccess {

    List<Map<String, Object>> getGameList() throws InputException;
    void clearGames() throws InputException;
    String addGame(Map<String, Object> game) throws InputException;
    boolean updateGame(String gameInfo, Map<String, Object> game) throws InputException;
    Map<String, Object> getGame(Object gameInfo) throws InputException;
    boolean joinGame(String username, String color, Object gameInfo) throws InputException;
    boolean leaveGame(String username, String color, String gameID) throws InputException;
}
