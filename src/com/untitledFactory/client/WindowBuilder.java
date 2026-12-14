package com.untitledFactory.client;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.event.*;
import java.awt.Color;

public class WindowBuilder {
    protected static JTextArea consoleText;
    public static void buildWindow () {
        JFrame frame = new JFrame("Hacktory " + Client.version);
        JButton pingButton = new JButton ("Ping server");
        pingButton.addActionListener (e -> {
            Client.pingServer1 ();
        });
        JButton echoButton = new JButton ("Echo server");
        echoButton.addActionListener (e -> {
            Client.echo ();
        });
        JButton countButton = new JButton ("Count server");
        countButton.addActionListener (e -> {
            Client.count ();
        });
        JButton disconnectButton = new JButton ("Disconnect from server");
        disconnectButton.addActionListener (e -> {
            Client.disconnect ();
        });
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener (new WindowAdapter () {
            @Override
            public void windowClosing (WindowEvent e) {
                Client.disconnect ();
            }
        });
        consoleText = new JTextArea ();
        consoleText.setLineWrap (true);
        consoleText.setEditable (false);
        consoleText.setRows (5);
        consoleText.setBackground (Color.BLACK);
        consoleText.setOpaque (true);
        consoleText.setForeground (Color.WHITE);
        consoleText.setFont (consoleText.getFont ().deriveFont (18f));
        JScrollPane console = new JScrollPane (consoleText);
        frame.setSize (1920, 1080);
        Box box = new Box (BoxLayout.Y_AXIS);
        box.add (pingButton);
        box.add (echoButton);
        box.add (countButton);
        box.add (disconnectButton);
        box.add (console);
        box.setBackground (Color.BLACK);
        box.setOpaque(true);
        frame.add (box, BorderLayout.CENTER);
        frame.setBackground (Color.BLACK);
        frame.setOpacity (1);
        frame.setVisible (true);
    }
}
