import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
public class GoBackN  {
    static final int PORT = 5000;
    static final int TOTAL = 8;
    static final int WINDOW = 4;
    public static void main(String[] args) throws Exception  {
        if (args.length == 0)  {
            System.out.println("Usage: java GoBackN receiver | sender");
            return;
        }
        if (args[0].equalsIgnoreCase("receiver")) receiver();
        else if (args[0].equalsIgnoreCase("sender")) sender();
        else System.out.println("Use receiver or sender.");
    }
    static void sender() throws Exception  {
        try (DatagramSocket socket = new DatagramSocket())  {
            socket.setSoTimeout(1500);
            InetAddress address = InetAddress.getByName("127.0.0.1");
            int base = 0;
            int end;
            boolean lossDone = false;
            while (base < TOTAL)  {
                end = Math.min(base + WINDOW, TOTAL);
                for (int seq = base; seq < end; seq++)  {
                    // Demonstrate one lost frame so Go-Back-N retransmission is visible.
                    if (seq == 2 && !lossDone)  {
                        System.out.println("Simulated loss of frame " + seq);
                        lossDone = true;
                        continue;
                    }
                    sendFrame(socket, address, seq);
                }
                boolean windowAcknowledged = false;
                while (!windowAcknowledged)  {
                    try  {
                        byte[] buffer = new byte[100];
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);
                        String ack = new String(packet.getData(), 0, packet.getLength());
                        if (ack.startsWith("ACK|"))  {
                            int ackNo = Integer.parseInt(ack.substring(4));
                            if (ackNo >= base) base = Math.min(ackNo + 1, TOTAL);
                            System.out.println("Cumulative ACK received: " + ackNo);
                            windowAcknowledged = base >= end;
                        }
                    } catch (SocketTimeoutException e)  {
                        System.out.println("Timeout: retransmitting frames from " + base + " to " + (end - 1));
                        for (int seq = base; seq < end; seq++) sendFrame(socket, address, seq);
                    }
                }
            }
            System.out.println("All frames acknowledged.");
        }
    }
    static void sendFrame(DatagramSocket socket, InetAddress address, int seq) throws Exception  {
        String message = "DATA|" + seq + "|Frame-" + (seq + 1);
        byte[] data = message.getBytes();
        socket.send(new DatagramPacket(data, data.length, address, PORT));
        System.out.println("Sent frame " + seq);
    }
    static void receiver() throws Exception  {
        try (DatagramSocket socket = new DatagramSocket(PORT))  {
            int expected = 0;
            System.out.println("Go-Back-N receiver ready...");
            while (expected < TOTAL)  {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                String message = new String(packet.getData(), 0, packet.getLength());
                String[] parts = message.split("\\|", 3);
                if (parts.length < 2 || !parts[0].equals("DATA")) continue;
                int seq = Integer.parseInt(parts[1]);
                if (seq == expected)  {
                    System.out.println("Accepted frame " + seq);
                    expected++;
                } else  {
                    System.out.println("Out of order frame " + seq + " discarded; expected " + expected);
                }
                byte[] ack = ("ACK|" + (expected - 1)).getBytes();
                socket.send(new DatagramPacket(ack, ack.length, packet.getAddress(), packet.getPort()));
            }
            System.out.println("All frames received.");
        }
    }
}
