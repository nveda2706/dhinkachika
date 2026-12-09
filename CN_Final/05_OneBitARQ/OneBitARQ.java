import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
public class OneBitARQ  {
    static final int PORT = 5000;
    static final int TOTAL = 5;
    public static void main(String[] args) throws Exception  {
        if (args.length == 0)  {
            System.out.println("Usage: java OneBitARQ receiver | sender");
            return;
        }
        if (args[0].equalsIgnoreCase("receiver"))  {
            receiver();
        } else if (args[0].equalsIgnoreCase("sender"))  {
            sender();
        } else  {
            System.out.println("Use receiver or sender.");
        }
    }
    static void sender() throws Exception  {
        try (DatagramSocket socket = new DatagramSocket())  {
            socket.setSoTimeout(2000);
            InetAddress address = InetAddress.getByName("127.0.0.1");
            int seq = 0;
            for (int i = 0; i < TOTAL; i++)  {
                String message = "DATA|" + seq + "|Frame-" + (i + 1);
                byte[] data = message.getBytes();
                boolean acknowledged = false;
                while (!acknowledged)  {
                    socket.send(new DatagramPacket(data, data.length, address, PORT));
                    System.out.println("Sent frame " + seq);
                    try  {
                        byte[] buffer = new byte[100];
                        DatagramPacket ackPacket = new DatagramPacket(buffer, buffer.length);
                        socket.receive(ackPacket);
                        String ack = new String(ackPacket.getData(), 0, ackPacket.getLength());
                        if (ack.equals("ACK|" + seq))  {
                            acknowledged = true;
                            System.out.println("ACK received for frame " + seq);
                        }
                    } catch (SocketTimeoutException e)  {
                        System.out.println("Timeout. Retransmitting frame " + seq);
                    }
                }
                seq = 1 - seq;
            }
            System.out.println("All frames sent successfully.");
        }
    }
    static void receiver() throws Exception  {
        try (DatagramSocket socket = new DatagramSocket(PORT))  {
            int expected = 0;
            int receivedCount = 0;
            System.out.println("Receiver ready...");
            while (receivedCount < TOTAL)  {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                String message = new String(packet.getData(), 0, packet.getLength());
                String[] parts = message.split("\\|", 3);
                if (parts.length < 2 || !parts[0].equals("DATA")) continue;
                int seq = Integer.parseInt(parts[1]);
                if (seq == expected)  {
                    System.out.println("Received frame " + seq + ": " + (parts.length == 3 ? parts[2] : ""));
                    expected = 1 - expected;
                    receivedCount++;
                } else  {
                    System.out.println("Duplicate frame " + seq + " discarded.");
                }
                int ackNumber = 1 - expected;
                byte[] ack = ("ACK|" + ackNumber).getBytes();
                socket.send(new DatagramPacket(ack, ack.length, packet.getAddress(), packet.getPort()));
            }
            System.out.println("All frames received.");
        }
    }
}
