package com.mycompany.multiclientchatsystem1;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ChatClient {

    public static void main(String[] args) {

        String host = "localhost";
        int port = 5000;

        try (
            Socket socket = new Socket(host, port);

            BufferedReader input = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            PrintWriter output = new PrintWriter(
                new OutputStreamWriter(
                    socket.getOutputStream(),
                    StandardCharsets.UTF_8
                ), true
            );

            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in)
            )
        ) {

            System.out.print("Enter username: ");

            String username = keyboard.readLine();

            output.println("JOIN " + username);

            String response = input.readLine();

            System.out.println(response);

            if (response == null ||
                !response.startsWith("OK JOIN")) {
                return;
            }

            // Thread for receiving server messages
            Thread receiver = new Thread(() -> {

                try {

                    String message;

                    while ((message = input.readLine()) != null) {
                        System.out.println(message);
                    }

                } catch (IOException e) {

                    System.out.println("Disconnected from server.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            System.out.println("Chat started!");
            System.out.println("Type /users to see users");
            System.out.println("Type /quit to exit");

            String message;

            while ((message = keyboard.readLine()) != null) {

                if (message.equalsIgnoreCase("/users")) {

                    output.println("USERS");

                } else if (message.equalsIgnoreCase("/quit")) {

                    output.println("QUIT");
                    break;

                } else {

                    output.println("MSG " + message);
                }
            }

        } catch (IOException e) {

            System.out.println("Connection Error: " + e.getMessage());
        }
    }
}
