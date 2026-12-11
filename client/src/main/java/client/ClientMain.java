package client;

import client.replLoops.*;
import client.serverRequests.ServerFacade;

import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) {
        var messaging = new ClientOutput();
        ServerFacade facade;
        if (args.length > 0 && args[0].equals("-p")) {
            facade = new ServerFacade(Integer.parseInt(args[1]));
        }
        else {
            facade = new ServerFacade();
        }
        new PreloginRepl(facade, messaging).run(new Scanner(System.in));
    }
}