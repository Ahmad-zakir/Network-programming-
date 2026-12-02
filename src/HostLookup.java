
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class HostLookup {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.print("Enter hostname: ");
        String hostname = input.nextLine().trim();

        if (hostname.isEmpty()) {
            System.out.println("Error: Hostname cannot be empty!");
            input.close();
            return;
        }

        try {
            System.out.println("\nLooking up: " + hostname);

            InetAddress[] addresses =
                    InetAddress.getAllByName(hostname);

            System.out.println("\nIP Addresses:");

            for (InetAddress address : addresses) {
                System.out.println(address.getHostAddress());
            }

            System.out.println("\nDNS lookup successful!");

        } catch (UnknownHostException e) {

            System.out.println(
                "Error: Unknown host - " + hostname
            );

        } catch (Exception e) {

            System.out.println(
                "Error: " + e.getMessage()
            );

        } finally {
            input.close();
        }
    }
}
