
public class Server {

    // Attributes
    private final String name;
    private final String host;
    private final int port;
    private final String protocol;

    // Constructor
    public Server(String name, String host, int port, String protocol) {
        this.name = name;
        this.host = host;
        this.port = port;
        this.protocol = protocol;
    }

    // Getter methods
    public String getName() {
        return name;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getProtocol() {
        return protocol;
    }

    // Display server information
    public void displayInfo() {
        System.out.println("Server Name: " + name);
        System.out.println("Host: " + host);
        System.out.println("Port: " + port);
        System.out.println("Protocol: " + protocol);
    }
}
