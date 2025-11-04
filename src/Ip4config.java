import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

public class Ip4config {
    private final Inet4Address address;
    private final short prefixLength;

    public Ip4config(Inet4Address address, short prefixLength) {
        this.address = address;
        this.prefixLength = prefixLength;
    }

    public Inet4Address getAddress() {
        return address;
    }

    public short getPrefixLength() {
        return prefixLength;
    }

    public InetAddress getNetworkAddress() {
        int mask = maskFromPrefix(prefixLength);
        int network = addressAsInt() & mask;
        return intToAddress(network);
    }

    public InetAddress getBroadcastAddress() {
        int mask = maskFromPrefix(prefixLength);
        int network = addressAsInt() & mask;
        int broadcast = network | ~mask;
        return intToAddress(broadcast);
    }

    public List<InetAddress> getHostAddresses() {
        List<InetAddress> hosts = new ArrayList<>();
        if (prefixLength >= 31) {
            return hosts;
        }
        int mask = maskFromPrefix(prefixLength);
        int network = addressAsInt() & mask;
        int broadcast = network | ~mask;
        for (int current = network + 1; current < broadcast; current++) {
            hosts.add(intToAddress(current));
        }
        return hosts;
    }

    private int addressAsInt() {
        byte[] octets = address.getAddress();
        int value = 0;
        for (byte octet : octets) {
            value = (value << 8) | (octet & 0xFF);
        }
        return value;
    }

    private static int maskFromPrefix(short prefix) {
        if (prefix <= 0) {
            return 0;
        }
        if (prefix >= 32) {
            return 0xFFFFFFFF;
        }
        long mask = 0xFFFFFFFFL << (32 - prefix);
        return (int) mask;
    }

    private static InetAddress intToAddress(int value) {
        byte[] octets = new byte[4];
        for (int i = 3; i >= 0; i--) {
            octets[i] = (byte) (value & 0xFF);
            value >>>= 8;
        }
        try {
            return InetAddress.getByAddress(octets);
        } catch (UnknownHostException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toString() {
        return address.getHostAddress() + "/" + prefixLength;
    }
}
