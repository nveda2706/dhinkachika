import java.io.*;
import java.net.*;
import java.util.Scanner;
public class UDPFileTransfer {
    static final int PORT=5000, BUFFER_SIZE=1024;
    public static void main(String[]args)throws Exception {
        if(args.length==0) {
            System.out.println("Usage: java UDPFileTransfer receiver | sender [receiverIP]");
            return;
        }
        if(args[0].equalsIgnoreCase("receiver")) {
            try(DatagramSocket socket=new DatagramSocket(PORT)) {
                byte[] meta=new byte[2048];
                DatagramPacket packet=new DatagramPacket(meta, meta.length);
                System.out.println("UDP file receiver waiting...");
                socket.receive(packet);
                String[] info=new String(packet.getData(), 0, packet.getLength()).split("\\|", 2);
                String name=new File(info[0]).getName();
                long fileSize=Long.parseLong(info[1]);
                InetAddress sender=packet.getAddress();
                int senderPort=packet.getPort();
                File output=new File("received_"+name);
                try(FileOutputStream fos=new FileOutputStream(output)) {
                    long received=0;
                    while(received<fileSize) {
                        byte[] buffer=new byte[BUFFER_SIZE];
                        DatagramPacket data=new DatagramPacket(buffer, buffer.length);
                        socket.receive(data);
                        int n=data.getLength();
                        fos.write(data.getData(), 0, n);
                        received+=n;
                    }
                }
                System.out.println("Received file: "+output.getName());
            }
        } else {
            Scanner sc=new Scanner(System.in);
            System.out.print("Enter file path: ");
            File file=new File(sc.nextLine());
            if(!file.isFile()) {
                System.out.println("File not found.");
                return;
            }
            String host=args.length>1?args[1]:"127.0.0.1";
            try(DatagramSocket socket=new DatagramSocket();FileInputStream fis=new FileInputStream(file)) {
                InetAddress address=InetAddress.getByName(host);
                byte[] metadata=(file.getName()+"|"+file.length()).getBytes();
                socket.send(new DatagramPacket(metadata, metadata.length, address, PORT));
                byte[] buffer=new byte[BUFFER_SIZE];
                int n;
                while((n=fis.read(buffer))!=-1)socket.send(new DatagramPacket(buffer, n, address, PORT));
                System.out.println("File sent. (Basic UDP transfer: no acknowledgements/retransmissions.)");
            }
        }
    }
}
