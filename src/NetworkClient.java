
import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class NetworkClient extends JFrame {

    private final JTextField hostField;
    private final JTextField portField;
    private final JTextField messageField;

    private final JComboBox<String> protocolBox;

    private final JButton connectButton;
    private final JButton disconnectButton;
    private final JButton sendButton;
    private final JButton clearButton;

    private final JTextArea logArea;
    private final JLabel statusLabel;

    private boolean connected = false;

    public NetworkClient() {

        setTitle("Network Client");
        setSize(650, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // Connection Settings Panel
        JPanel settingsPanel = new JPanel(
            new GridLayout(2, 3, 10, 10)
        );

        settingsPanel.setBorder(
            BorderFactory.createTitledBorder("Connection Settings")
        );

        hostField = new JTextField("localhost");
        portField = new JTextField("8080");

        protocolBox = new JComboBox<>(
            new String[]{"TCP", "UDP", "HTTP", "HTTPS"}
        );

        settingsPanel.add(new JLabel("Host:"));
        settingsPanel.add(new JLabel("Port:"));
        settingsPanel.add(new JLabel("Protocol:"));

        settingsPanel.add(hostField);
        settingsPanel.add(portField);
        settingsPanel.add(protocolBox);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");
        sendButton = new JButton("Send");
        clearButton = new JButton("Clear");

        buttonPanel.add(connectButton);
        buttonPanel.add(disconnectButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(clearButton);

        // Message Panel
        JPanel messagePanel = new JPanel(new BorderLayout(5, 5));

        messagePanel.setBorder(
            BorderFactory.createTitledBorder("Send Message")
        );

        messageField = new JTextField();
        messagePanel.add(messageField, BorderLayout.CENTER);
        messagePanel.add(buttonPanel, BorderLayout.SOUTH);

        // Log Area
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(logArea);

        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Message / Log Area")
        );

        // Status Panel
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        statusLabel = new JLabel("Status: Disconnected");
        statusLabel.setForeground(Color.RED);

        statusPanel.add(statusLabel);

        // Add components to main panel
        mainPanel.add(settingsPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messagePanel, BorderLayout.CENTER);
        bottomPanel.add(statusPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Initial button states
        disconnectButton.setEnabled(false);
        sendButton.setEnabled(false);

        // Event Listeners

        connectButton.addActionListener(e -> connect());

        disconnectButton.addActionListener(e -> disconnect());

        sendButton.addActionListener(e -> sendMessage());

        clearButton.addActionListener(e -> clearLog());

        messageField.addActionListener(e -> sendMessage());

        log("Application started.");
        log("Status: Disconnected.");
    }

    // Validate Host and Port
    private boolean validateInput() {

        String host = hostField.getText().trim();
        String portText = portField.getText().trim();

        if (host.isEmpty()) {
            showError("Host cannot be empty!");
            return false;
        }

        if (host.length() > 253 ||
            !host.matches(
                "(?i)^(localhost|[a-z0-9]" +
                "[a-z0-9.-]*[a-z0-9])$"
            ) && !host.matches("(?i)^[a-z0-9]$")) {

            showError("Invalid hostname!");
            return false;
        }

        try {

            int port = Integer.parseInt(portText);

            if (port < 1 || port > 65535) {
                showError("Port must be between 1 and 65535!");
                return false;
            }

        } catch (NumberFormatException e) {

            showError("Port must be a valid number!");
            return false;
        }

        return true;
    }

    // Connect
    private void connect() {

        if (connected) {
            return;
        }

        if (!validateInput()) {
            return;
        }

        String host = hostField.getText().trim();
        String port = portField.getText().trim();
        String protocol = (String) protocolBox.getSelectedItem();

        connected = true;

        statusLabel.setText("Status: Connected");
        statusLabel.setForeground(new Color(0, 150, 0));

        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
        sendButton.setEnabled(true);

        hostField.setEnabled(false);
        portField.setEnabled(false);
        protocolBox.setEnabled(false);

        log("Connected successfully!");
        log("Host: " + host);
        log("Port: " + port);
        log("Protocol: " + protocol);
    }

    // Disconnect
    private void disconnect() {

        if (!connected) {
            return;
        }

        connected = false;

        statusLabel.setText("Status: Disconnected");
        statusLabel.setForeground(Color.RED);

        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        sendButton.setEnabled(false);

        hostField.setEnabled(true);
        portField.setEnabled(true);
        protocolBox.setEnabled(true);

        log("Disconnected from server.");
    }

    // Send Message
    private void sendMessage() {

        if (!connected) {
            showError("Please connect first!");
            return;
        }

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            showError("Message cannot be empty!");
            return;
        }

        log("Sent: " + message);

        messageField.setText("");
    }

    // Clear Log
    private void clearLog() {

        logArea.setText("");
        messageField.setText("");

        log("Log cleared.");
    }

    // Display Log with Time
    private void log(String message) {

        String time = LocalTime.now().format(
            DateTimeFormatter.ofPattern("HH:mm:ss")
        );

        logArea.append("[" + time + "] " + message + "\n");

        logArea.setCaretPosition(
            logArea.getDocument().getLength()
        );
    }

    // Display Error Message
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Input Error",
            JOptionPane.ERROR_MESSAGE
        );

        log("ERROR: " + message);
    }

    // Main Method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            NetworkClient client = new NetworkClient();
            client.setVisible(true);

        });
    }
}
