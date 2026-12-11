package server;

import dataaccess.*;
import handlers.*;
import io.javalin.Javalin;
import websocket.WebSocketHandler;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Server {


    private final Javalin javalin;
    private final WebSocketHandler webSocketHandler;
    final DatabaseManager dataAccess;
    final UserAccess userData;
    final AuthAccess  authData;
    final GameAccess gameData;
    InAndOut inAndOut;
    Clear clear;
    User user;
    Game game;


    public Server() {
        try {
            this.dataAccess = new DatabaseManager();
        } catch (InputException ex) {
            throw new RuntimeException("Failed to initialize database: " + ex.getMessage());
        }
        this.userData = dataAccess.getUserData();
        this.authData = dataAccess.getAuthData();
        this.gameData = dataAccess.getGameData();
        this.webSocketHandler = new WebSocketHandler(authData, gameData);
        this.inAndOut = new InAndOut(authData);
        this.clear = new Clear(inAndOut, authData, userData, gameData);
        this.user = new User(userData, authData, inAndOut);
        this.game = new Game(authData, gameData, inAndOut);
        javalin = Javalin.create(config -> {
            config.staticFiles.add("web");
            config.router.apiBuilder(() -> {
                delete("/db", ctx -> clear.clearDB(ctx));
                post("/user", ctx -> user.register(ctx));
                post("/session", ctx -> user.login(ctx));
                delete("/session", ctx -> user.logout(ctx));
                get("/game", ctx -> game.gameList(ctx));
                get("/game/{gameName}", ctx -> game.getGame(ctx));
                post("/game", ctx -> game.addGame(ctx));
                post("/game/{gameID}", ctx -> game.updateGame(ctx));
                put("/game", ctx -> game.joinGame(ctx));
                ws("/ws", webSocketHandler::configure);
            });
        });
    }

    public int run(int desiredPort) {
        javalin.start(desiredPort);
        return javalin.port();
    }

    public void stop() {
        javalin.stop();
    }
}
