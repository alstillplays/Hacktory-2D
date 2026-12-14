package com.untitledFactory.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.*;
import java.net.Socket;
import java.io.PrintWriter;

public class Server {
    protected static ArrayList <Socket> clients = new ArrayList <Socket> ();
    protected static Connector connector;
    protected static ServerSocket server;
    public static void main (String [] args) {
        System.out.println ("Running server v0.0.1-alpha.5");
        try {
            server = new ServerSocket (42069, 10);
            connector = new Connector ();
            Closer closer = new Closer ();
            connector.start ();
            closer.start ();
        } catch (IOException e) {
            System.err.println ("Well, you made it this far, which is not a good thing. More info below.\n" + e.getMessage ());
        }
    }

    public static void disconnectClient (Socket client) {
        try {
            client.close ();
        } catch (IOException e) {
            System.err.println (e.getMessage ());
        } finally {
            synchronized (clients) {
                clients.remove (client);
            }
        }
    }

    public static void count (PrintWriter countPrinter) {
        int clientCount;
        synchronized (clients) {
            clientCount = clients.size ();
        }
        countPrinter.println ("COUNT;" + clientCount);
    }

    public static void addClient (Socket client) {
        clients.add (client);
    }
}