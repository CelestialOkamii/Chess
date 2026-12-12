package dataaccess;

import chess.*;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.sql.*;
import java.util.*;

public class GameDataAccess implements GameAccess{

    @Override
    public void clearGames() throws InputException {
        String sql = "TRUNCATE TABLE game_data";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        } catch (SQLException ex) {
            throw new InputException("500", "Error: Internal error");
        }
    }

    @Override
    public List<Map<String, Object>> getGameList() throws InputException {
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement("SELECT * FROM game_data")) {
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                Map<String, Object> details = new HashMap<>();
                details.put("gameID", String.valueOf(rs.getInt("game_id")));
                details.put("whiteUsername", rs.getString("white_username"));
                details.put("blackUsername", rs.getString("black_username"));
                details.put("gameName", rs.getString("game_name"));
                details.put("game", fromJson(rs.getString("game")));
                result.add(details);
            }
        } catch (SQLException ex) {
            throw new InputException("500", "Error: Internal error in getGameList");
        }
        return result;
    }

    @Override
    public String addGame(Map<String, Object> game) throws InputException{
        int id = -1;
        String addStatement = "INSERT INTO game_data (white_username, black_username, game_name, game) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(addStatement, PreparedStatement.RETURN_GENERATED_KEYS)) {
            if (game.get("whiteUsername") == null) {
                stmt.setNull(1, Types.VARCHAR);
            }
            else {
                stmt.setString(1, String.valueOf(game.get("whiteUsername")));
            }
            if (game.get("blackUsername") == null) {
                stmt.setNull(2, Types.VARCHAR);
            }
            else {
                stmt.setString(2, String.valueOf(game.get("blackUsername")));
            }
            stmt.setString(3, String.valueOf(game.get("gameName")));
            stmt.setString(4, toJson(new ChessGame()));
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                id = keys.getInt(1);
            }
        } catch (SQLException ex) {
            throw new InputException("500", "Error: Internal error in addGame");
        }
        if (id == -1) {
            return null;
        }
        return String.valueOf(id);
    }


    @Override
    public boolean updateGame(String gameName, Map<String, Object> game) throws InputException {
        String sql = "UPDATE game_data SET game = ? WHERE game_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, toJson((ChessGame) game.get("game")));
            statement.setInt(2, Integer.parseInt(gameName));
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new InputException("500", "Error: Internal error in updateGame");
        }
    }


    @Override
    public boolean joinGame(String username, String color, Object gameInfo) throws InputException {
        String team = "white_username";
        String intStmt = " = ? WHERE game_id = ?";
        String stringStmt = " = ? WHERE game_name = ?";
        String stmt;
        String setInfo = (String) gameInfo;
        if (!color.equals("whiteUsername")) {
            team = "black_username";
        }
        if (canBeInt(gameInfo)) {
            stmt = intStmt;
        }
        else {
            stmt = stringStmt;
        }
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement("UPDATE game_data SET " + team + stmt)) {
            statement.setString(1, username);
            statement.setString(2, setInfo);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new InputException("500", "Error: Internal error in joinGame");
        }
        return true;
    }

    @Override
    public boolean leaveGame(String username, String color, String gameID) throws InputException {
        String team;
        if (color.equals("whiteUsername")) {
            team = "white_username";
        }
        else if (color.equals("blackUsername")) {
            team = "black_username";
        }
        else {
            throw new InputException("400", "Error: The color you provided is not an option. Please choose white or black.");
        }
        String sql = "UPDATE game_data SET " + team + " = NULL WHERE game_id = ? AND " + team + " = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, Integer.parseInt(gameID));
            statement.setString(2, username);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new InputException("500", "Error: Internal error in leaveGame");
        }
    }


    @Override
    public Map<String, Object> getGame(Object gameInfo) throws InputException {
        Map<String, Object> gameData = new HashMap<>();
        String stringStmt = "SELECT * FROM game_data WHERE game_name = ?";
        String intStmt = "SELECT * FROM game_data WHERE game_id = ?";
        String stmt;
        if (canBeInt(gameInfo)) {
            stmt = intStmt;
        }
        else {
            stmt = stringStmt;
        }
        String gameStuff = String.valueOf(gameInfo);;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement statement = conn.prepareStatement(stmt)) {
            statement.setString(1, gameStuff);
            ResultSet rs = statement.executeQuery();
            if (!rs.next()) {
                throw new InputException("401", "Error: We were unable to find this game in our system, please choose" +
                        "another game to join.");
            }
            else {
                gameData.put("gameID", rs.getString("game_id"));
                gameData.put("whiteUsername", rs.getString("white_username"));
                gameData.put("blackUsername", rs.getString("black_username"));
                gameData.put("gameName", gameStuff);
                gameData.put("game", fromJson(rs.getString("game")));
            }
        } catch (SQLException ex) {
            throw new InputException("500", "Error: Internal error in getGame");
        }
        return gameData;
    }


    private boolean canBeInt(Object gameInfo) {
        try {
            Integer.parseInt((String) gameInfo);
            return true;
        }
        catch (Exception ex) {
            return false;
        }
    }

    private String toJson(ChessGame game) {
        Gson gson = new GsonBuilder()
                .enableComplexMapKeySerialization()
                .create();
        return gson.toJson(game);
    }


    private ChessGame fromJson(String game) {
        Gson gson = new GsonBuilder()
                .enableComplexMapKeySerialization()
                .create();
        return gson.fromJson(game, ChessGame.class);
    }
}
