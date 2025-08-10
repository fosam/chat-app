import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class ChatClientUI {
    private String username;
    private String host;
    private static final int PORT = 12345;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    // Swing components
    private JFrame frame;
    private JTextArea messageArea;
    private JTextField inputField;
    private JButton sendButton;
    private JLabel headerLabel;

    public ChatClientUI() {
        askUserInfo();
        buildGUI();
    }

    // Step 1: Ask for username and server IP
    private void askUserInfo() {
        username = JOptionPane.showInputDialog(
            null,
            "Enter your username:",
            "Login",
            JOptionPane.PLAIN_MESSAGE
        );
        if (username == null || username.trim().isEmpty()) {
            System.exit(0);
        }

        host = JOptionPane.showInputDialog(
            null,
            "Enter server IP (leave blank for localhost):",
            "Server IP",
            JOptionPane.PLAIN_MESSAGE
        );
        if (host == null || host.trim().isEmpty()) {
            host = "localhost";
        }
    }

    // Step 2: Build and layout the Swing UI
    private void buildGUI() {
        frame = new JFrame("Chat - " + username);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(5,5));

        // Header
        headerLabel = new JLabel("Connected as: " + username);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        frame.add(headerLabel, BorderLayout.NORTH);

        // Message area
        messageArea = new JTextArea();
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(messageArea);
        frame.add(scroll, BorderLayout.CENTER);

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout(5,5));
        inputField = new JTextField();
        sendButton = new JButton("Send");
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        frame.add(inputPanel, BorderLayout.SOUTH);

        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null);  // center on screen

        // Listeners
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        // On close, clean up socket
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                cleanup();
            }
        });
    }

    // Step 3: Connect to server and start reader thread
    private void start() throws IOException {
        socket = new Socket(host, PORT);
        in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        // Send initial join notice
        out.println(username + " has joined.");

        // Reader thread
        new Thread(() -> {
            String msg;
            try {
                while ((msg = in.readLine()) != null) {
                    String line = msg;
                    SwingUtilities.invokeLater(() -> {
                        messageArea.append(line + "\n");
                        // auto-scroll
                        messageArea.setCaretPosition(messageArea.getDocument().getLength());
                    });
                }
            } catch (IOException e) {
                // server disconnected
            }
        }).start();

        frame.setVisible(true);
    }

    // Step 4: Send user’s message
    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        out.println(username + ": " + text);
        inputField.setText("");
    }

    // Clean up socket on exit
    private void cleanup() {
        try {
            if (out != null) out.println(username + " has left.");
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new ChatClientUI().start();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Unable to connect to server:\n" + e.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}
