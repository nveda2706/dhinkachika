import java.net.*;
import java.io.*;
import java.util.*;
public class TCPServer {
    static ArrayList<PrintWriter> clients=new ArrayList<>();
    public static void main(String[]args)throws Exception {
        ServerSocket server=new ServerSocket(5000);
        System.out.println("Chat server started...");
        while(true) {
            Socket socket=server.accept();
            System.out.println("Client connected");
            new ClientHandler(socket).start();
        }
    }
    static void broadcast(String message) {
        synchronized(clients) {
            for(PrintWriter out:clients)out.println(message);
        }
    }
    static class ClientHandler extends Thread {
        Socket socket;
        BufferedReader in;
        PrintWriter out;
        ClientHandler(Socket socket) {
            this.socket=socket;
        }
        public void run() {
            try {
                in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out=new PrintWriter(socket.getOutputStream(), true);
                synchronized(clients) {
                    clients.add(out);
                }
                String message;
                while((message=in.readLine())!=null) {
                    if(message.equalsIgnoreCase("/exit"))break;
                    System.out.println("Received: "+message);
                    broadcast(message);
                }
            } catch(Exception e) {
                System.out.println("Client disconnected");
            } finally {
                synchronized(clients) {
                    clients.remove(out);
                }
                try {
                    socket.close();
                } catch(Exception e) {
                    System.out.println(e);
                }
            }
        }
    }
}
