import java.io.*;
import java.net.*;
import java.util.Scanner;
public class ClientTCP {
    public static void main(String[]args)throws Exception {
        String host=args.length>0?args[0]:"127.0.0.1";
        Scanner sc=new Scanner(System.in);
        System.out.println("1. Say Hello  2. File Transfer");
        System.out.print("Choice: ");
        int choice=sc.nextInt();
        sc.nextLine();
        try(Socket socket=new Socket(host, 3333);DataInputStream in=new DataInputStream(socket.getInputStream());DataOutputStream out=new DataOutputStream(socket.getOutputStream())) {
            if(choice==1) {
                out.writeUTF("HELLO");
                System.out.print("Enter message: ");
                String str=sc.nextLine();
                out.writeUTF(str);
                System.out.println("Server: "+in.readUTF());
            } else if(choice==2) {
                System.out.print("Enter file path: ");
                File file=new File(sc.nextLine());
                if(!file.isFile()) {
                    System.out.println("File not found.");
                    return;
                }
                out.writeUTF("FILE");
                out.writeUTF(file.getName());
                out.writeLong(file.length());
                try(FileInputStream fis=new FileInputStream(file)) {
                    byte[] buffer=new byte[4096];
                    int n;
                    while((n=fis.read(buffer))!=-1)out.write(buffer, 0, n);
                }
                System.out.println(in.readUTF());
            } else System.out.println("Invalid choice.");
        }
    }
}
