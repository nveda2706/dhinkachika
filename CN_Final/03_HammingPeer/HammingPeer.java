import java.io.*;
import java.net.*;
import java.util.Scanner;
public class HammingPeer  {
    static final int PORT = 5000;
    static int[] generateHamming(String data)  {
        int[] code = new int[13];
        int j = 0;
        for (int i = 1; i <= 12; i++)  {
            if ((i & (i - 1)) != 0) code[i] = data.charAt(j++) - '0';
        }
        for (int p : new int[] {
            1, 2, 4, 8
        }
        )  {
            int parity = 0;
            for (int i = 1; i <= 12; i++) if ((i & p) != 0) parity ^= code[i];
            code[p] = parity;
        }
        return code;
    }
    static int detectAndCorrect(int[] code)  {
        int syndrome = 0;
        for (int p : new int[] {
            1, 2, 4, 8
        }
        )  {
            int parity = 0;
            for (int i = 1; i <= 12; i++) if ((i & p) != 0) parity ^= code[i];
            if (parity != 0) syndrome += p;
        }
        if (syndrome > 0 && syndrome <= 12) code[syndrome] ^= 1;
        return syndrome;
    }
    static String extractData(int[] code)  {
        StringBuilder data = new StringBuilder();
        for (int i = 1; i <= 12; i++) if ((i & (i - 1)) != 0) data.append(code[i]);
        return data.toString();
    }
    static String bitsToString(int[] code)  {
        StringBuilder s = new StringBuilder();
        for (int i = 1; i <= 12; i++) s.append(code[i]);
        return s.toString();
    }
    public static void main(String[] args) throws Exception  {
        if (args.length < 1 || !(args[0].equalsIgnoreCase("server") || args[0].equalsIgnoreCase("client")))  {
            System.out.println("Usage: java HammingPeer server | client [serverIP]");
            return;
        }
        if (args[0].equalsIgnoreCase("server"))  {
            try (ServerSocket server = new ServerSocket(PORT))  {
                System.out.println("Hamming receiver waiting on port " + PORT);
                try (Socket socket = server.accept();
                DataInputStream in = new DataInputStream(socket.getInputStream());
                DataOutputStream out = new DataOutputStream(socket.getOutputStream()))  {
                    String frame = in.readUTF();
                    int[] code = new int[13];
                    for (int i = 1; i <= 12; i++) code[i] = frame.charAt(i - 1) - '0';
                    System.out.println("Received codeword: " + frame);
                    int error = detectAndCorrect(code);
                    String data = extractData(code);
                    String message = "" + (char) Integer.parseInt(data, 2);
                    System.out.println(error == 0 ? "No error detected." : "Error at bit position " + error + " corrected.");
                    System.out.println("Corrected codeword: " + bitsToString(code));
                    System.out.println("Recovered ASCII: " + message);
                    out.writeUTF("Corrected codeword: " + bitsToString(code) + " | Message: " + message);
                }
            }
        } else  {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter one character: ");
            String input = sc.nextLine();
            if (input.length() != 1 || input.charAt(0) > 127)  {
                System.out.println("Enter exactly one ASCII character.");
                return;
            }
            String data = String.format("%8s", Integer.toBinaryString(input.charAt(0))).replace(' ', '0');
            int[] code = generateHamming(data);
            System.out.println("Original 8-bit ASCII: " + data);
            System.out.println("12-bit Hamming code: " + bitsToString(code));
            System.out.print("Enter error position (1-12, 0 for no error): ");
            int pos = sc.nextInt();
            if (pos < 0 || pos > 12)  {
                System.out.println("Invalid position.");
                return;
            }
            if (pos != 0) code[pos] ^= 1;
            String host = args.length >= 2 ? args[1] : "127.0.0.1";
            try (Socket socket = new Socket(host, PORT);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream()))  {
                out.writeUTF(bitsToString(code));
                System.out.println(in.readUTF());
            }
        }
    }
}
