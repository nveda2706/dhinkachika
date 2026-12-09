import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;

public class SelectiveRepeat {
    static final int PORT = 5000;
    static final int TOTAL = 8;
    static final int WINDOW = 4;

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java SelectiveRepeat receiver | sender");
            return;
        }

        if (args[0].equalsIgnoreCase("receiver")) {
            receiver();
        } else if (args[0].equalsIgnoreCase("sender")) {
            sender();
        } else {
            System.out.println("Use receiver or sender.");
        }
    }

    static void sender() throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(1000);
            InetAddress address = InetAddress.getByName("127.0.0.1");

            boolean[] acked = new boolean[TOTAL];
            long[] sentAt = new long[TOTAL];
            int base = 0;
            int next = 0;

            while (base < TOTAL) {
                // Send frames while there is space in the window.
                while (next < base + WINDOW && next < TOTAL) {
                    sendFrame(socket, address, next);
                    sentAt[next] = System.currentTimeMillis();
                    next++;
                }

                // Receive an individual ACK. Selective Repeat does not
                // discard later ACKs just because an earlier one is missing.
                try {
                    byte[] buffer = new byte[100];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    String message = new String(
                        packet.getData(), 0, packet.getLength()
                    );

                    if (message.startsWith("ACK|")) {
                        int ackNumber = Integer.parseInt(message.substring(4));

                        if (ackNumber >= 0 && ackNumber < TOTAL) {
                            acked[ackNumber] = true;
                            System.out.println("ACK received for frame " + ackNumber);
                        }
                    }
                } catch (SocketTimeoutException e) {
                    // A timeout is checked below for each unacknowledged frame.
                }

                // Retransmit only the frames whose individual ACK has not arrived.
                long currentTime = System.currentTimeMillis();
                for (int i = base; i < next; i++) {
                    if (!acked[i] && currentTime - sentAt[i] >= 2000) {
                        sendFrame(socket, address, i);
                        sentAt[i] = currentTime;
                        System.out.println("Timeout: retransmitted frame " + i);
                    }
                }

                // Slide the window past all consecutively acknowledged frames.
                while (base < TOTAL && acked[base]) {
                    base++;
                }
            }

            System.out.println("All frames acknowledged.");
        }
    }

    static void sendFrame(
        DatagramSocket socket, InetAddress address, int sequenceNumber
    ) throws Exception {
        String message = "DATA|" + sequenceNumber + "|Frame-" + (sequenceNumber + 1);
        byte[] data = message.getBytes();

        DatagramPacket packet = new DatagramPacket(
            data, data.length, address, PORT
        );
        socket.send(packet);
        System.out.println("Sent frame " + sequenceNumber);
    }

    static void receiver() throws Exception {
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            boolean[] received = new boolean[TOTAL];
            int receivedCount = 0;

            System.out.println("Selective Repeat receiver ready...");

            while (receivedCount < TOTAL) {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(
                    packet.getData(), 0, packet.getLength()
                );
                String[] parts = message.split("\\|", 3);

                if (parts.length < 2 || !parts[0].equals("DATA")) {
                    continue;
                }

                int sequenceNumber = Integer.parseInt(parts[1]);

                if (sequenceNumber >= 0 && sequenceNumber < TOTAL) {
                    if (!received[sequenceNumber]) {
                        received[sequenceNumber] = true;
                        receivedCount++;
                        System.out.println("Buffered frame " + sequenceNumber);
                    }

                    // Send an individual ACK, including for duplicate frames.
                    byte[] ack = ("ACK|" + sequenceNumber).getBytes();
                    DatagramPacket ackPacket = new DatagramPacket(
                        ack, ack.length, packet.getAddress(), packet.getPort()
                    );
                    socket.send(ackPacket);
                }
            }

            System.out.println("All frames received.");
        }
    }
}
