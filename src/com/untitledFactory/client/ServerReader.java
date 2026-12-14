package com.untitledFactory.client;

import java.util.*;

public class ServerReader extends Thread {
    private volatile boolean isPinging = false;
    private volatile boolean isCounting = false;
    private volatile boolean isEchoing = false;
    private Scanner reciever;
    private String serverMessage;
    
    public ServerReader (Scanner r) {
        super ();
        reciever = r;
    }

    public void run () {
        while (Client.running) {
            try {
                serverMessage = reciever.nextLine ();
            } catch (NoSuchElementException e) {
                if (Client.running) System.err.println (e.getMessage ());
                else System.out.println ("Connection intentionally closed.");
                serverMessage = null;
            }
            if (serverMessage != null) {
                if (serverMessage.equals ("SERVER_CLOSING")) {
                    Client.printToConsole (serverMessage);
                    Client.disconnect ();
                } else if (isPinging && serverMessage.equals ("PONG")) {
                    isPinging = false;
                    Client.printToConsole (Client.pingServer2 ());
                } else if (isEchoing && serverMessage.length () >= 5 && serverMessage.substring (0, 5).equals ("ECHO;")) {
                    isEchoing = false;
                    Client.printToConsole (serverMessage);
                } else if (isCounting && serverMessage.length () >= 6 && serverMessage.substring (0, 6).equals ("COUNT;")) {
                    isCounting = false;
                    Client.printToConsole (serverMessage);
                } else Client.printToConsole ("The server sent an unexpected or invalid message: " + serverMessage);
            }
        }
        reciever.close ();
    }

    public void startPinging () {
        isPinging = true;
    }

    public void startEchoing () {
        isEchoing = true;
    }

    public void startCounting () {
        isCounting = true;
    }
}
