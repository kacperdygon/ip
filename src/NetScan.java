import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class NetScan {
    private final List<Ip4config> interfaces;

    public NetScan() throws SocketException {
        this.interfaces = discoverInterfaces();
    }

    public List<Ip4config> getInterfaces() {
        return interfaces;
    }

    public List<InetAddress> scanReachableHosts(Ip4config config, int timeoutMillis) {
        List<InetAddress> reachable = new ArrayList<>();
        for (InetAddress host : config.getHostAddresses()) {
            try {
                if (host.isReachable(timeoutMillis)) {
                    reachable.add(host);
                }
            } catch (Exception ignored) {
            }
        }
        return reachable;
    }

    private List<Ip4config> discoverInterfaces() throws SocketException {
        List<Ip4config> result = new ArrayList<>();
        Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
        while (networkInterfaces.hasMoreElements()) {
            NetworkInterface networkInterface = networkInterfaces.nextElement();
            if (!networkInterface.isUp() || networkInterface.isLoopback()) {
                continue;
            }
            for (InterfaceAddress interfaceAddress : networkInterface.getInterfaceAddresses()) {
                InetAddress address = interfaceAddress.getAddress();
                if (!(address instanceof Inet4Address)) {
                    continue;
                }
                Inet4Address ipv4 = (Inet4Address) address;
                short prefix = interfaceAddress.getNetworkPrefixLength();
                if (prefix < 0 || prefix > 32) {
                    continue;
                }
                result.add(new Ip4config(ipv4, prefix));
            }
        }
        return result;
    }
}
