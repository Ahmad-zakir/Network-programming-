package com.mycompany.multiclientchatsystem1;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ChatClientGUI extends JFrame {

    private final JTextField hostField;
    private final JTextField portField;
    private final JTextField usernameField;
    private final JTextField messageField;

    private final JTextArea chatArea;

    private final JButton connectButton;
    private final JButton sendButton;
    private final JButton usersButton;
    private final JButton quitButton;

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private volatile boolean connected = false;

    public ChatClientGUI() {

        setTitle("Java TCP Chat System");

        setSize(600, 450);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        // Connection panel
        JPanel topPanel = new JPanel();

        hostField = new JTextField("localhost", 10);
        portField = new JTextField("5000", 5);
        usernameField = new JTextField(10);

        connectButton = new JButton("Connect");

        topPanel.add(new JLabel("Host:"));
        topPanel.add(hostField);

        topPanel.add(new JLabel("Port:"));
        topPanel.add(portField);

        topPanel.add(new JLabel("Username:"));
        topPanel.add(usernameField);

        topPanel.add(connectButton);

        // Chat area
        chatArea = new JTextArea();

        chatArea.setEditable(false);

        JScrollPane scrollPane =
                new JScrollPane(chatArea);

        // Bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout());

        messageField = new JTextField();

        JPanel buttonsPanel = new JPanel();

        sendButton = new JButton("Send");
        usersButton = new JButton("Users");
        quitButton = new JButton("Quit");

        buttonsPanel.add(usersButton);
        buttonsPanel.add(sendButton);
        buttonsPanel.add(quitButton);

        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(buttonsPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        sendButton.setEnabled(false);
        usersButton.setEnabled(false);
        quitButton.setEnabled(false);
        messageField.setEnabled(false);

        // Button actions
        connectButton.addActionListener(e -> connect());

        sendButton.addActionListener(e -> sendMessage());

        messageField.addActionListener(e -> sendMessage());

        usersButton.addActionListener(e -> sendUsers());

        quitButton.addActionListener(e -> disconnect());
    }

    // Connect to server
    private void connect() {

        try {

            String host = hostField.getText().trim();

            int port = Integer.parseInt(
                    portField.getText().trim()
            );

            String username = usernameField.getText().trim();

            socket = new Socket(host, port);

            input = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            output = new PrintWriter(
                socket.getOutputStream(), true
            );

            output.println("JOIN " + username);

            String response = input.readLine();

            if (response == null ||
                !response.startsWith("OK JOIN")) {

                appendMessage(response == null
                        ? "Server disconnected."
                        : response);

                socket.close();
                return;
            }

            connected = true;

            appendMessage("Connected successfully!");

            connectButton.setEnabled(false);
            sendButton.setEnabled(true);
            usersButton.setEnabled(true);
            quitButton.setEnabled(true);
            messageField.setEnabled(true);

            // Background thread
            Thread receiver = new Thread(() -> {

                try {

                    String message;

                    while (connected &&
                           (message = input.readLine()) != null) {

                        String received = message;

                        SwingUtilities.invokeLater(
                            () -> appendMessage(received)
                        );
                    }

                } catch (IOException e) {

                    if (connected) {
                        SwingUtilities.invokeLater(
                            () -> appendMessage("Connection lost.")
                        );
                    }

                } finally {

                    SwingUtilities.invokeLater(() -> {
                        connected = false;
                        setDisconnectedControls();
                    });
                }
            });

            receiver.setDaemon(true);
            receiver.start();

        } catch (IOException | NumberFormatException e) {

            appendMessage("Error: " + e.getMessage());
        }
    }

    // Send message
    private void sendMessage() {

        String message = messageField.getText().trim();

        if (connected && !message.isEmpty()) {

            output.println("MSG " + message);

            messageField.setText("");
        }
    }

    // Show online users
    private void sendUsers() {

        if (connected) {
            output.println("USERS");
        }
    }

    // Disconnect
    private void disconnect() {

        if (connected) {

            output.println("QUIT");

            connected = false;

            try {
                socket.close();
            } catch (IOException e) {
                appendMessage("Error closing socket.");
            }

            appendMessage("Disconnected.");
        }

        setDisconnectedControls();
    }

    private void setDisconnectedControls() {

        connectButton.setEnabled(true);
        sendButton.setEnabled(false);
        usersButton.setEnabled(false);
        quitButton.setEnabled(false);
        messageField.setEnabled(false);
    }

    // Display message
    private void appendMessage(String message) {

        chatArea.append(message + "\n");

        chatArea.setCaretPosition(
                chatArea.getDocument().getLength()
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ChatClientGUI gui = new ChatClientGUI();

            gui.setVisible(true);
        });
    }
}
