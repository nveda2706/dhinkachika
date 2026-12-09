import java.io.*;
import java.net.*;
public class ServerTCP {
    public static void main(String[]args)throws Exception {
        try(ServerSocket server=new ServerSocket(3333)) {
            System.out.println("Calculator server waiting...");
            while(true) {
                try(Socket socket=server.accept();DataInputStream in=new DataInputStream(socket.getInputStream());DataOutputStream out=new DataOutputStream(socket.getOutputStream())) {
                    String type=in.readUTF();
                    double a=in.readDouble(), b=in.readDouble();
                    double answer;
                    if(type.equals("ARITH")) {
                        String op=in.readUTF();
                        switch(op) {
                            case "+":answer=a+b;
                            break;
                            case "-":answer=a-b;
                            break;
                            case "*":answer=a*b;
                            break;
                            case "/":if(b==0) {
                                out.writeUTF("Cannot divide by zero.");
                                continue;
                            }
                            answer=a/b;
                            break;
                            default:out.writeUTF("Invalid operator.");
                            continue;
                        }
                    } else if(type.equals("TRIG")) {
                        String op=in.readUTF();
                        double radians=Math.toRadians(a);
                        switch(op) {
                            case "sin":answer=Math.sin(radians);
                            break;
                            case "cos":answer=Math.cos(radians);
                            break;
                            case "tan":if(Math.abs(Math.cos(radians))<1e-10) {
                                out.writeUTF("tan is undefined for this angle.");
                                continue;
                            }
                            answer=Math.tan(radians);
                            break;
                            default:out.writeUTF("Invalid trigonometric function.");
                            continue;
                        }
                    } else {
                        out.writeUTF("Invalid calculator type.");
                        continue;
                    }
                    out.writeUTF("Result = "+answer);
                }
            }
        }
    }
}
