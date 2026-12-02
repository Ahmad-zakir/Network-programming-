import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class HostNameExample {

    public static void main(String[] args) {

        try (Scanner input = new Scanner(System.in)) {
            System.out.print("Enter Hostname: ");
            String hostname = input.nextLine();
            try {
                InetAddress address =
                        InetAddress.getByName(hostname);
                
                System.out.println("Hostname: "
                        + hostname);
                
                System.out.println("IP Address: "
                        + address.getHostAddress());
                
            } catch (UnknownHostException e) {
                
                System.out.println("Error: Hostname not found!");
                
            }

        }