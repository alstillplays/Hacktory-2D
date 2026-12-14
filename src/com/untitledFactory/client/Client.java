package com.untitledFactory.client;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.io.IOException;
import java.util.*;
import java.io.PrintWriter;

public class Client {
    private static Socket client;
    private static Scanner reciever;
    private static PrintWriter sender;
    protected static volatile boolean running = true;
    private static long pingStartTime;
    private static long pingEndTime;
    private static ServerReader reader;
    private static String serverMessage;

    public static final String version = "v0.0.1-alpha.5";
    public static void main (String [] args) {
        WindowBuilder.buildWindow ();
        printToConsole ("Running client " + version);
        try {
            client = new Socket ();
            InetSocketAddress serverAddr = new InetSocketAddress ("143.47.96.91", 42069);
            client.connect (serverAddr);
            reciever = new Scanner (client.getInputStream ());
            reader = new ServerReader (reciever);
            sender = new PrintWriter (client.getOutputStream (), true);
            printToConsole ("Houston, this is Tranquility Base. The Eagle has landed.");
            sender.println ("Houston, this is Tranquility Base. The Eagle has landed.");
            serverMessage = reciever.nextLine ();
            printToConsole (serverMessage);
            if (!serverMessage.equals ("Roger, Tranquility, we copy you on the ground. You've got a bunch of guys about to turn blue. We're breathing again. Thanks a lot.")) {
                reciever.close ();
                client.close ();
                System.exit (0);
            } else if (serverMessage.equals ("Roger, Tranquility, we copy you on the ground. You've got a bunch of guys about to turn blue. We're breathing again. Thanks a lot.")) {
                reader.start ();
            }
        } catch (IOException e) {
            printToConsole (e.getMessage ());
        }
    }

    public static void pingServer1 () {
        reader.startPinging ();
        pingStartTime = System.nanoTime ();
        sender.println ("PING");
    }

    public static String pingServer2 () {
        pingEndTime = System.nanoTime ();
        return ("PONG recieved in " + (pingEndTime - pingStartTime) + " nanoseconds (" + ((pingEndTime - pingStartTime) / 1000000.0) + " milliseconds)");
    }

    public static void echo () {
        reader.startEchoing ();
        sender.println ("ECHO;bingle bongle dingle dangle");
    }

    public static void count () {
        reader.startCounting();
        sender.println ("COUNT");
    }

    public static void echo (String echoMessage) {
        reader.startEchoing ();
        sender.println ("ECHO; " + echoMessage);
    }

    public static void printToConsole (String line) {
        System.out.println (line);
        WindowBuilder.consoleText.append ("\n" + line);
    }

    public static void disconnect () {
        sender.println ("DISCONNECT");
        running = false;
        try {
            client.close ();
            sender.close ();
            reciever.close ();
        } catch (IOException e) {
            System.err.println ("Couldn't disconnect. More info: " + e.getMessage ());
        }
        System.exit (0);
    }
}
