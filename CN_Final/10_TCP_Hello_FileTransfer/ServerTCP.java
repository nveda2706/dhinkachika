import java.io.*;
import java.net.*;
public class ServerTCP {
    public static void main(String[]args)throws Exception {
        try(ServerSocket server=new ServerSocket(3333)) {
            System.out.println("TCP server waiting on port 3333...");
            while(true) {
                try(Socket socket=server.accept();DataInputStream in=new DataInputStream(socket.getInputStream());DataOutputStream out=new DataOutputStream(socket.getOutputStream())) {
                    String choice=in.readUTF();
                    if(choice.equals("HELLO")) {
                        String str=in.readUTF();
                        System.out.println("Client: "+str);
                        out.writeUTF("Hello from server!");
                    } else if(choice.equals("FILE")) {
                        String fileName=in.readUTF();
                        long size=in.readLong();
                        File file=new File("received_"+new File(fileName).getName());
                        try(FileOutputStream fos=new FileOutputStream(file)) {
                            byte[] buffer=new byte[4096];
                            long remaining=size;
                            while(remaining>0) {
                                int n=in.read(buffer, 0, (int)Math.min(buffer.length, remaining));
                                if(n==-1)throw new EOFException("File transfer interrupted");
                                fos.write(buffer, 0, n);
                                remaining-=n;
                            }
                        }
                        System.out.println("Received file: "+file.getName());
                        out.writeUTF("File received successfully.");
                    } else out.writeUTF("Invalid option.");
                }
            }
        }
    }
}
