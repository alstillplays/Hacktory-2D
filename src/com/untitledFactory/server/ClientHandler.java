package com.untitledFactory.server;

import java.net.Socket;
import java.util.*;
import java.io.IOException;
import java.io.PrintWriter;

public class ClientHandler extends Thread {
    private Socket client;
    private Scanner clientReciever;
    private PrintWriter clientSender;
    private volatile boolean running = true;
    //private String sentMessage;
    private String recievedMessage;

    public ClientHandler (Socket clientSocket) {
        super ();
        client = clientSocket;

    }

    public void run () {
        while (running) {
            try {
                recievedMessage = clientReciever.nextLine ();
                if (recievedMessage.equals ("DISCONNECT")) {
                    printCommand (recievedMessage);
                    running = false;
                } else if (recievedMessage.equals ("PING")) {
                    printCommand (recievedMessage);
                    clientSender.println ("PONG");
                } else if (recievedMessage.length () >= 5 && recievedMessage.substring (0, 5).equals ("ECHO;")) {
                    printCommand (recievedMessage);
                    echoBack (recievedMessage);
                } else if (recievedMessage.equals ("COUNT")) {
                    printCommand (recievedMessage);
                    Server.count (clientSender);
                }
            } catch (NoSuchElementException e) {
                System.err.println (e.getMessage ());
                running = false;
            }
        }
        clientReciever.close ();
        Server.disconnectClient (client);
    }

    public void echoBack (String echo) {
        String echoMessage = echo.substring (5);
        if (echoMessage.equals ("bingle bongle dingle dangle")) clientSender.println ("ECHO;yickedy doo, yickedy dah");
        else clientSender.println ("ECHO;" + echoMessage);
    }

    public void printCommand (String command) {
        String printString = "CLIENT;" + client.getRemoteSocketAddress () + ";" + command;
        System.out.println (printString);
    }

    public boolean checkHandshake () {
        try {
            clientReciever = new Scanner (client.getInputStream ());
            clientSender = new PrintWriter (client.getOutputStream (), true);
            client.setSoTimeout (5000);
            recievedMessage = clientReciever.nextLine ();
            System.out.println (recievedMessage);
            if (recievedMessage != null) {
                if (recievedMessage.equals ("Houston, this is Tranquility Base. The Eagle has landed.") && !Server.connector.isFull) {
                    System.out.println ("Roger, Tranquility, we copy you on the ground. You've got a bunch of guys about to turn blue. We're breathing again. Thanks a lot.");
                    clientSender.println ("Roger, Tranquility, we copy you on the ground. You've got a bunch of guys about to turn blue. We're breathing again. Thanks a lot.");
                    synchronized (Server.clients) {
                        Server.addClient (client);
                    }
                    client.setSoTimeout (0);
                    return true;
                }
                try {
                    client.close ();
                    System.out.println ("lmao bot get kicked");
                } catch (IOException e) {
                    System.err.println ("This client was not rejected successfully. More info: " + e.getMessage ());
                }
            }
        } catch (NoSuchElementException | IOException e) {
            try {
                client.close ();
            } catch (IOException f) {}
            System.out.println ("lmao bot get kicked");
        }
        return false;
    }
}
