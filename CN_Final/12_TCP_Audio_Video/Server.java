import java.io.*;
import java.net.*;
public class Server {
    public static void main(String[]args)throws Exception {
        try(ServerSocket server=new ServerSocket(3334)) {
            System.out.println("File receiver waiting on port 3334...");
            while(true) {
                try(Socket socket=server.accept();DataInputStream in=new DataInputStream(socket.getInputStream());DataOutputStream out=new DataOutputStream(socket.getOutputStream())) {
                    String fileName=in.readUTF();
                    long fileSize=in.readLong();
                    File output=new File("received_"+new File(fileName).getName());
                    try(FileOutputStream fos=new FileOutputStream(output)) {
                        byte[] buffer=new byte[4096];
                        long remaining=fileSize;
                        while(remaining>0) {
                            int n=in.read(buffer, 0, (int)Math.min(buffer.length, remaining));
                            if(n==-1)throw new EOFException("Transfer interrupted");
                            fos.write(buffer, 0, n);
                            remaining-=n;
                        }
                    }
                    System.out.println("Received: "+output.getName());
                    out.writeUTF("Transfer completed.");
                }
            }
        }
    }
}
