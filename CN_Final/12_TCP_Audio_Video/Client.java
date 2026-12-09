import java.io.*;
import java.net.*;
import java.util.Scanner;
public class Client {
    public static void main(String[]args)throws Exception {
        String host=args.length>0?args[0]:"127.0.0.1";
        Scanner sc=new Scanner(System.in);
        System.out.print("Enter audio/video file path: ");
        File file=new File(sc.nextLine());
        if(!file.isFile()) {
            System.out.println("File not found.");
            return;
        }
        try(Socket socket=new Socket(host, 3334);DataOutputStream out=new DataOutputStream(socket.getOutputStream());DataInputStream in=new DataInputStream(socket.getInputStream());FileInputStream fis=new FileInputStream(file)) {
            out.writeUTF(file.getName());
            out.writeLong(file.length());
            byte[] buffer=new byte[4096];
            int n;
            while((n=fis.read(buffer))!=-1)out.write(buffer, 0, n);
            System.out.println(in.readUTF());
        }
    }
}
