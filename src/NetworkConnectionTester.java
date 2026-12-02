
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.io.IOException;
import java.util.Scanner;

public class NetworkConnectionTester {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("     NETWORK CONNECTION TESTER");
        System.out.println("==================================");

        // Get Hostname
        System.out.print("Enter Hostname: ");
        String hostname = input.nextLine().trim();

        // Validate Hostname
        if (hostname.isEmpty()
                || hostname.length() > 253
                || hostname.matches(".*\\s+.*")
                || !hostname.matches("[a-zA-Z0-9.:-]+")) {

            System.out.println("ERROR: Invalid hostname!");
            System.err.println(
                "[DIAGNOSTIC] Hostname validation failed: "
                + hostname
            );

            input.close();
            return;
        }

        // Get Port
        System.out.print("Enter Port (1-65535): ");
        String portText = input.nextLine().trim();

        int port;

        try {
            port = Integer.parseInt(portText);

            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException(
                    "Port must be between 1 and 65535."
                );
            }

        } catch (NumberFormatException e) {

            System.out.println(
                "ERROR: Port must be a valid integer!"
            );

            System.err.println(
                "[DIAGNOSTIC] Invalid port input: " + portText
            );

            input.close();
            return;

        } catch (IllegalArgumentException e) {

            System.out.println("ERROR: " + e.getMessage());
            System.err.println(
                "[DIAGNOSTIC] " + e.getMessage()
            );

            input.close();
            return;
        }

        // Get configurable Timeout
        System.out.print("Enter Timeout in milliseconds (default 3000): ");
        String timeoutText = input.nextLine().trim();

        int timeout = 3000;

        if (!timeoutText.isEmpty()) {
            try {
                timeout = Integer.parseInt(timeoutText);

                if (timeout < 1 || timeout > 60000) {
                    throw new IllegalArgumentException(
                        "Timeout must be between 1 and 60000 ms."
                    );
                }

            } catch (NumberFormatException e) {

                System.out.println(
                    "ERROR: Timeout must be a valid integer!"
                );

                System.err.println(
                    "[DIAGNOSTIC] Invalid timeout: " + timeoutText
                );

                input.close();
                return;

            } catch (IllegalArgumentException e) {

                System.out.println("ERROR: " + e.getMessage());
                System.err.println(
                    "[DIAGNOSTIC] " + e.getMessage()
                );

                input.close();
                return;
            }
        }

        System.out.println("\nResolving hostname: " + hostname);

        try {

            // Resolve Hostname
            InetAddress[] addresses =
                    InetAddress.getAllByName(hostname);

            System.out.println("Hostname resolved successfully!");

            boolean connected = false;

            // Try each resolved IP address
            for (InetAddress address : addresses) {

                System.out.println(
                    "\nTesting IP: " + address.getHostAddress()
                );

                try (Socket socket = new Socket()) {

                    // Attempt TCP connection with timeout
                    socket.connect(
                        new InetSocketAddress(address, port),
                        timeout
                    );

                    connected = true;

                    System.out.println(
                        "SUCCESS: Connection established!"
                    );

                    System.out.println(
                        "Host: " + hostname
                    );

                    System.out.println(
                        "IP Address: " + address.getHostAddress()
                    );

                    System.out.println(
                        "Port: " + port
                    );

                    System.out.println(
                        "Connection Status: Connected"
                    );

                    System.err.println(
                        "[DIAGNOSTIC] TCP connection successful."
                    );

                    break;

                } catch (SocketTimeoutException e) {

                    System.out.println(
                        "ERROR: Connection timed out. "
                        + "The server did not respond in time."
                    );

                    System.err.println(
                        "[DIAGNOSTIC] SocketTimeoutException: "
                        + e.getMessage()
                    );

                } catch (ConnectException e) {

                    System.out.println(
                        "ERROR: Connection refused. "
                        + "The server may not be listening on this port."
                    );

                    System.err.println(
                        "[DIAGNOSTIC] ConnectException: "
                        + e.getMessage()
                    );

                } catch (NoRouteToHostException e) {

                    System.out.println(
                        "ERROR: No route to the destination host."
                    );

                    System.err.println(
                        "[DIAGNOSTIC] NoRouteToHostException: "
                        + e.getMessage()
                    );

                } catch (SecurityException e) {

                    System.out.println(
                        "ERROR: Connection blocked by security settings."
                    );

                    System.err.println(
                        "[DIAGNOSTIC] SecurityException: "
                        + e.getMessage()
                    );

                } catch (IOException e) {

                    System.out.println(
                        "ERROR: Network connection failed."
                    );

                    System.err.println(
                        "[DIAGNOSTIC] IOException: "
                        + e.getMessage()
                    );
                }
            }

            if (!connected) {
                System.out.println(
                    "\nFINAL RESULT: Unable to connect to the server."
                );
            }

        } catch (UnknownHostException e) {

            System.out.println(
                "ERROR: Hostname could not be found. "
                + "Check the hostname or DNS connection."
            );

            System.err.println(
                "[DIAGNOSTIC] UnknownHostException: "
                + e.getMessage()
            );

        } finally {

            input.close();

            System.out.println("\nTest completed.");
        }
    }
}
