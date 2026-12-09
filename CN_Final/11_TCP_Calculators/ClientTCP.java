import java.io.*;
import java.net.*;
import java.util.Scanner;
public class ClientTCP {
    public static void main(String[]args)throws Exception {
        String host=args.length>0?args[0]:"127.0.0.1";
        Scanner sc=new Scanner(System.in);
        System.out.println("1. Arithmetic  2. Trigonometry");
        System.out.print("Choice: ");
        int choice=sc.nextInt();
        String type=choice==1?"ARITH":choice==2?"TRIG":"";
        if(type.isEmpty()) {
            System.out.println("Invalid choice.");
            return;
        }
        System.out.print("Enter first number / angle in degrees: ");
        double a=sc.nextDouble();
        double b=0;
        if(type.equals("ARITH")) {
            System.out.print("Enter second number: ");
            b=sc.nextDouble();
        }
        System.out.print(type.equals("ARITH")?"Enter operator (+,-,*,/): ":"Enter function (sin, cos, tan): ");
        String op=sc.next();
        try(Socket socket=new Socket(host, 3333);DataInputStream in=new DataInputStream(socket.getInputStream());DataOutputStream out=new DataOutputStream(socket.getOutputStream())) {
            out.writeUTF(type);
            out.writeDouble(a);
            out.writeDouble(b);
            out.writeUTF(op);
            System.out.println(in.readUTF());
        }
    }
}
