
import java.util.Scanner;

public class ServerDirectory {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("===== Server Directory =====");

        System.out.print("Enter Server Name: ");
        String serverName = input.nextLine();

        System.out.print("Enter Server IP Address: ");
        String ipAddress = input.nextLine();

        System.out.print("Enter Server Port: ");
        int port = input.nextInt();

        System.out.println("\n===== Server Information =====");
        System.out.println("Server Name: " + serverName);
        System.out.println("IP Address: " + ipAddress);
        System.out.println("Port: " + port);

        System.out.println("\nServer Directory created successfully!");

        input.close();
    }
}
