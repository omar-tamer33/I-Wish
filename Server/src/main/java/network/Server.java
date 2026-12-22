package network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {

    public static final int PORT = 5005;

    private final List<Socket> clients = new ArrayList<>();
    private volatile ServerSocket serverSocket;
    private volatile boolean running;
    private volatile IOException failure;

    
    public void start() {
        try (ServerSocket socket = new ServerSocket(PORT)) {
            serverSocket = socket;
            running = true;
            System.out.println("Server listening on port " + PORT);

            while (running) {
                Socket client = socket.accept();
                synchronized (clients) {
                    clients.add(client);
                }
                System.out.println("Client connected: " + client.getInetAddress());

                new Thread(() -> {
                    new ClientHandler(client).serve();
                    synchronized (clients) {
                        clients.remove(client);
                    }
                }).start();
            }

        } catch (IOException e) {
            boolean stoppedOnPurpose = serverSocket != null && !running;
            if (!stoppedOnPurpose) {          
                failure = e;
                e.printStackTrace();
            }
        } finally {
            running = false;
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();         
            }
        } catch (IOException ignored) {
        }
        synchronized (clients) {
            for (Socket client : new ArrayList<>(clients)) {
                try {
                    client.close();           
                } catch (IOException ignored) {
                }
            }
            clients.clear();
        }
    }

    public boolean isRunning() {
        return running;
    }

    public IOException getFailure() {
        return failure;
    }

    public static void main(String[] args) {
        new Server().start();
    }
}