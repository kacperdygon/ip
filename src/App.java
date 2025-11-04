import java.net.InetAddress;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        NetScan netScan = new NetScan();
        List<Ip4config> interfaces = netScan.getInterfaces();
        if (interfaces.isEmpty()) {
            System.out.println("Brak interfejsow IPv4.");
            return;
        }
        Ip4config chosen = chooseInterface(interfaces);
        if (chosen == null) {
            return;
        }
        System.out.println(
                "Skanowanie podsieci " + chosen.getNetworkAddress().getHostAddress() + "/" + chosen.getPrefixLength());
        List<InetAddress> reachable = netScan.scanReachableHosts(chosen, 500);
        if (reachable.isEmpty()) {
            System.out.println("Brak aktywnych hostow.");
        } else {
            System.out.println("Aktywne hosty:");
            for (InetAddress host : reachable) {
                System.out.println(host.getHostAddress());
            }
        }
    }

    private static Ip4config chooseInterface(List<Ip4config> interfaces) {
        Ip4config result = null;
        try (Scanner scanner = new Scanner(System.in)) {
            while (result == null) {
                for (int i = 0; i < interfaces.size(); i++) {
                    System.out.println((i + 1) + ") " + interfaces.get(i));
                }
                System.out.print("Wybierz interfejs: ");
                String line = scanner.nextLine();
                try {
                    int choice = Integer.parseInt(line.trim());
                    if (choice >= 1 && choice <= interfaces.size()) {
                        result = interfaces.get(choice - 1);
                        continue;
                    }
                } catch (NumberFormatException ignored) {
                }
                System.out.println("Nieprawidlowy wybor.");
            }
        }
        return result;
    }
}
