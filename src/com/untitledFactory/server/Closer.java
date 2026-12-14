package com.untitledFactory.server;

import java.util.Scanner;

public class Closer extends Thread {
    private boolean checking = true;
    private Scanner input = new Scanner (System.in);
    public Closer () {
        super ();
    }

    public void run () {
        while (checking) {
            if (input.nextLine ().equalsIgnoreCase("close")) {
                System.out.println ("Closing the server...");
                checking = false;
                Server.connector.closeConnector ();
            }
        }
    }
}