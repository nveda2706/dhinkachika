import java.net.*;
import java.io.*;
import java.util.*;
public class TCPClient {
    public static void main(String[]args)throws Exception {
        String host=args.length>0?args[0]:"127.0.0.1";
        Socket socket=new Socket(host, 5000);
        System.out.println("Connected to chat server");
        BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out=new PrintWriter(socket.getOutputStream(), true);
        Scanner sc=new Scanner(System.in);
        Thread receive=new Thread(()-> {
            try {
                String message;while((message=in.readLine())!=null)System.out.println("Message: "+message);
            } catch(Exception e) {
                System.out.println("Connection closed");
            }
        }
        );
        receive.start();
        while(true) {
            String message=sc.nextLine();
            out.println(message);
            if(message.equalsIgnoreCase("/exit"))break;
        }
        socket.close();
        sc.close();
    }
}
