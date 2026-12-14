package com.untitledFactory.server;

import java.io.IOException;
import java.net.Socket;
import java.lang.Thread;
import java.io.PrintWriter;

public class Connector extends Thread {
    private volatile boolean running = true;
    private volatile boolean handshakeSuccess;

    protected volatile boolean isFull;

    public Connector () {
        super ();
    }

    public void run () {
            while (running) {
                try {
                    Socket client = Server.server.accept ();
                    ClientHandler handler = new ClientHandler (client);
                    synchronized (Server.clients) {
                        isFull = Server.clients.size () >= 5;
                        if (!isFull) {
                            handshakeSuccess = handler.checkHandshake ();
                        }
                    }
                    if (isFull) {
                        PrintWriter fullNotifier = new PrintWriter(client.getOutputStream (), true);
                        fullNotifier.println ("FULL: Sorry, the server is full. (max 5 clients)");
                        fullNotifier.close ();
                    } else if (handshakeSuccess) handler.start ();
                    if (!running) break;
                } catch (IOException e) {
                    if (running) System.err.println (e.getMessage ());
                    else System.err.println ("The server has been intentionally closed.");
                }
            }
    }

    public void closeConnector () {
        try {
            running = false;
            Server.server.close ();
            synchronized (Server.clients) {
                for (Socket c: Server.clients) {
                    PrintWriter closeSender = new PrintWriter (c.getOutputStream (), true);
                    closeSender.println ("SERVER_CLOSING");
                }
            }
        } catch (IOException e) {
            System.err.println ("Server did not close successfully. More information: " + e.getMessage ());
        }
    }
}