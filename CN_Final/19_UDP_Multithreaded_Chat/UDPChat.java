import java.net.*;
import java.util.*;
public class UDPChat  {
    public static void main(String[] args) throws Exception  {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter your port: ");
        int myPort = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter peer IP address: ");
        String peerIP = sc.nextLine();
        System.out.print("Enter peer port: ");
        int peerPort = sc.nextInt();
        sc.nextLine();
        DatagramSocket socket = new DatagramSocket(myPort);
        InetAddress address = InetAddress.getByName(peerIP);
        System.out.println("Chat started...");
        Thread receive = new Thread(() ->  {
            try  {
                while (true)  {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    System.out.println("\nPeer: " + message);
                }
            } catch (Exception e)  {
                System.out.println("Receiving stopped");
            }
        }
        );
        receive.start();
        while (true)  {
            String message = sc.nextLine();
            byte[] data = message.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length, address, peerPort);
            socket.send(packet);
            if (message.equalsIgnoreCase("/exit")) break;
        }
        socket.close();
        sc.close();
    }
}
