package client;

import java.util.List;
import java.util.Map;

public class ClientOutput {

    public ClientOutput() {}

    public void opening() {
        String title = "\u001B[1;38;2;36;100;65m";
        String greeting = "\u001B[38;2;36;100;65m";
        String reset = "\u001B[0m";
        System.out.println(title + "Welcome to Blunder Brothers Chess Server!" + reset);
        System.out.println(greeting + "The chess site where celebrating your pain is our pleasure!" + reset);
        givePreHelp();
    }


    public void closing() {
        String darkGrey = "\u001B[3;38;2;105;105;105m";
        String reset = "\u001B[0m";
        successfulOperation("-quit");
        System.out.println(darkGrey + "Thanks for Playing!" + reset);
    }


    public void successfulOperation(String operation) {
        String lightGrey = "\u001B[38;2;190;190;190m";
        String reset = "\u001B[0m";
        if (operation.equals("-login")) {
            System.out.println(lightGrey + "Successfully logged in." + reset);
        } else if (operation.equals("-register")) {
            System.out.println(lightGrey + "Successfully registered." + reset);
        } else if (operation.equals("-logout")) {
            System.out.println(lightGrey + "Successfully logged out." + reset);
        } else if (operation.equals("-makegame")) {
            System.out.println(lightGrey + "Successfully created game." + reset);
        } else if (operation.equals("-joingame")) {
            System.out.println(lightGrey + "Successfully joined game." + reset);
        } else if (operation.equals("-observegame")) {
            System.out.println(lightGrey + "Successfully joined game as an observer." + reset);
        } else if (operation.equals("-gamelist")) {
            System.out.println(lightGrey + "Successfully retrieved game list." + reset);
        }
        else if (operation.equals("-quit")) {
            System.out.println(lightGrey + "Successfully exited program" + reset);
        }
    }


    public void givePreHelp() {
        String heading = "\u001B[1;38;2;80;220;120m";
        String operation = "\u001B[38;2;36;100;65m";
        String description = "\u001B[3;38;2;105;105;105m";
        String reset = "\u001B[0m";
        System.out.println(heading + "AVAILABLE COMMANDS" + reset);
        System.out.println(operation + "-help" + description + "    - Display all available commands" + reset);
        System.out.println(operation + "-login <USERNAME> <PASSWORD>" + description + "    - Log into your account" + reset);
        System.out.println(operation + "-register <USERNAME> <PASSWORD> <EMAIL>" + description + "    - Create a new account" + reset);
        System.out.println(operation + "-quit" + description + "    - Exit the application" + reset);
    }


    public void givePostHelp() {
        String heading = "\u001B[1;38;2;80;220;120m";
        String operation = "\u001B[38;2;36;100;65m";
        String description = "\u001B[3;38;2;105;105;105m";
        String reset = "\u001B[0m";
        System.out.println(heading + "AVAILABLE COMMANDS" + reset);
        System.out.println(operation + "-help" + description + "    - Display all available commands" + reset);
        System.out.println(operation + "-logout" + description + "    - Log out of your account" + reset);
        System.out.println(operation + "-gamelist" + description + "    - Display all available games" + reset);
        System.out.println(operation + "-makegame <GAME NAME> <PLAYER COLOR>" + description + "    - Create a new game" + reset);
        System.out.println(operation + "-joingame <GAME NAME> <PLAYER COLOR>" + description + "    - Join an existing " +
                "game as White or Black" + reset);
        System.out.println(operation + "-observegame <GAME NAME>" + description + "    - Watch an existing game without playing" + reset);
    }


    public void giveGameHelp() {
        String heading = "\u001B[1;38;2;80;220;120m";
        String operation = "\u001B[38;2;36;100;65m";
        String description = "\u001B[3;38;2;105;105;105m";
        String reset = "\u001B[0m";
        System.out.println(heading + "AVAILABLE COMMANDS" + reset);
        System.out.println(operation + "-help" + description + "    - Display all available commands" + reset);
        System.out.println(operation + "-redraw" + description + "    - Redraw the chessboard" + reset);
        System.out.println(operation + "-move <MOVE> " + description + "    - Moves a chess piece. Here is an example: " +
                "-move e2 e4" + reset);
        System.out.println(operation + "-resign " + description + "    - Confirms that you are willing to leave the game" + reset);
        System.out.println(operation + "-leavegame" + description + "    - Leaves the game you are either playing in or observing. " +
                "Keep in mind that leaving while you are playing means that you have forfeited the game and cannot rejoin." + reset);
        System.out.println(operation + "-showmoves <PIECE POSITION>" + description + "    - Highlights all of the possible tiles a " +
                "chosen piece can move to" + reset);
    }


    public void giveError(String replStage, String message) {
        if (replStage.equals("pre")) {
            givePreHelp();
        }
        else if (replStage.equals("post")) {
            givePostHelp();
        }
//        else {
//            giveGameHelp();
//        }
        System.out.println("\u001B[0;31m" + message);
    }


    public void giveGameList(List<Map<String, Object>> games) {
        String title = "\u001B[1;38;2;36;100;65m";
        String gameName = "\u001B[3;38;2;65;105;180m";
        String player = "\u001B[38;2;105;105;105m";
        String reset = "\u001B[0m";
        System.out.println(title + "GAME LIST" + reset);
        for (Map<String, Object> game : games) {
            String name = (String) game.get("gameName");
            String white = (String) game.get("whiteUsername");
            String black = (String) game.get("blackUsername");
            System.out.println(gameName + name + reset);
            System.out.println(player + "White: " + (white == null ? "Available" : white) + reset);
            System.out.println(player + "Black: " + (black == null ? "Available" : black) + reset);
            System.out.println();
        }
    }
}