import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Multi-threaded chat server.  
 * Listens for client connections, then broadcasts each message to all clients.
 */
public class ChatServer {
    private static final int PORT = 12345;
    // Thread-safe set of all client handlers
    private static final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Chat server starting on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                // Accept new client
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getRemoteSocketAddress());
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Broadcast message to all clients
    static void broadcast(String message, ClientHandler exclude) {
        for (ClientHandler client : clients) {
            if (client != exclude) {
                client.send(message);
            }
        }
    }

    // Remove client on disconnect
    static void remove(ClientHandler client) {
        clients.remove(client);
        System.out.println("Client disconnected: " + client.socket.getRemoteSocketAddress());
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Greeting
                out.println("Welcome to Chat! Type messages and hit Enter.");

                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println("Received: " + msg);
                    broadcast(msg, this);
                }
            } catch (IOException e) {
                // Client disconnected or error
            } finally {
                cleanup();
            }
        }

        void send(String message) {
            out.println(message);
        }

        void cleanup() {
            try { socket.close(); } catch (IOException ignored) {}
            remove(this);
        }
    }
}
