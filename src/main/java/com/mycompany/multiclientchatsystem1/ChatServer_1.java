
package com.mycompany.multiclientchatsystem1;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer_1 {
public class ClientHandler implements Runnable {


    public ClientHandler(Socket socket) {
    }

    @Override
    public void run() {
        System.out.println("Client is being handled...");
    }
    }
    private static final int PORT = 5000;
    private static final int THREAD_POOL_SIZE = 10;

    private ServerSocket serverSocket;
    private ExecutorService pool;

    public void startServer() {

        pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        try {
            serverSocket = new ServerSocket(PORT);

            System.out.println("Chat Server Started...");
            System.out.println("Waiting for clients on port " + PORT);

            while (!serverSocket.isClosed()) {

                Socket clientSocket = serverSocket.accept();

                System.out.println("New client connected: "
                        + clientSocket.getInetAddress());

                // HandleClient should implement Runnable
                pool.execute(new ClientHandler(clientSocket));
            }

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());

        } finally {
            pool.shutdown();
        }
    }
}
