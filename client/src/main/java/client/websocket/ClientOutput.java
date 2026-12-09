package client.websocket;

import java.util.List;
import java.util.Map;

public class ClientOutput {

    public ClientOutput() {}

    public void opening() {

    }


    public void closing() {

    }


    public String successfulOperation(String operation) {

    }


    public void givePreHelp() {
        String heading = "\u001B[1;38;2;80;220;120m";
        String command = "\u001B[38;2;36;100;65m";
        String description = "\u001B[3;38;2;105;105;105m";
        String reset = "\u001B[0m";
        System.out.println(heading + "AVAILABLE COMMANDS" + reset);
        System.out.println(command + "help" + description + "    - Display available commands" + reset);
        System.out.println(command + "login <USERNAME> <PASSWORD>" + description + "    - Log into your account" + reset);
        System.out.println(command + "register <USERNAME> <PASSWORD> <EMAIL>" + description + "    - Create a new account" + reset);
        System.out.println(command + "quit" + description + "    - Exit the application" + reset);
    }


    public void givePostHelp() {
        String heading = "\u001B[1;38;2;80;220;120m";
        String command = "\u001B[38;2;36;100;65m";
        String description = "\u001B[3;38;2;105;105;105m";
        String reset = "\u001B[0m";
        System.out.println(heading + "AVAILABLE COMMANDS" + reset);
        System.out.println(command + "help" + description + "    - Display available commands" + reset);
        System.out.println(command + "logout" + description + "    - Log out of your account" + reset);
        System.out.println(command + "gamelist" + description + "    - Display all available games" + reset);
        System.out.println(command + "makegame <GAME NAME>" + description + "    - Create a new game" + reset);
        System.out.println(command + "joingame <GAME NUMBER> <PLAYER COLOR>" + description + "    - Join an existing game as White or Black" + reset);
        System.out.println(command + "observegame <GAME NUMBER>" + description + "    - Watch an existing game without playing" + reset);
    }


    public void giveError(String message) {
        System.out.println("\u001B[1;31m" + "ERROR: " + "\u001B[0;31m" + message + "\u001B");
    }


    public void giveGameList(List<Map<String, Object>> games) {

    }
}