import java.net.InetAddress;

public class NetworkInfo {
    public static void main(String[] args) throws Exception {

        InetAddress local =
                InetAddress.getLocalHost();

        System.out.println("Local Host Name: "
                + local.getHostName());
    }
}
