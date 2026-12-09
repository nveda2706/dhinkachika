import java.io.*;
import java.net.*;
import java.util.Scanner;
public class CRCPeer  {
    static final int PORT = 5001;
    static final String GENERATOR = "1011";
    static String calculateCRC(String data, String generator)  {
        String dividend = data + "0".repeat(generator.length() - 1);
        char[] bits = dividend.toCharArray();
        for (int i = 0; i <= bits.length - generator.length(); i++)  {
            if (bits[i] == '1') for (int j = 0; j < generator.length(); j++) bits[i + j] = bits[i + j] == generator.charAt(j) ? '0' : '1';
        }
        return new String(bits, bits.length - generator.length() + 1, generator.length() - 1);
    }
    static boolean checkCRC(String frame, String generator)  {
        char[] bits = frame.toCharArray();
        for (int i = 0; i <= bits.length - generator.length(); i++)  {
            if (bits[i] == '1') for (int j = 0; j < generator.length(); j++) bits[i + j] = bits[i + j] == generator.charAt(j) ? '0' : '1';
        }
        for (int i = bits.length - generator.length() + 1; i < bits.length; i++) if (bits[i] != '0') return false;
        return true;
    }
    static String correctSingleBitError(String received, String generator)  {
        if (checkCRC(received, generator)) return received;
        for (int i = 0; i < received.length(); i++)  {
            char[] test = received.toCharArray();
            test[i] = test[i] == '0' ? '1' : '0';
            String candidate = new String(test);
            if (checkCRC(candidate, generator)) return candidate;
        }
        return null;
    }
    public static void main(String[] args) throws Exception  {
        if (args.length < 1 || !(args[0].equalsIgnoreCase("server") || args[0].equalsIgnoreCase("client")))  {
            System.out.println("Usage: java CRCPeer server | client [serverIP]");
            return;
        }
        if (args[0].equalsIgnoreCase("server"))  {
            try (ServerSocket server = new ServerSocket(PORT))  {
                System.out.println("CRC receiver waiting on port " + PORT);
                try (Socket socket = server.accept(); DataInputStream in = new DataInputStream(socket.getInputStream()); DataOutputStream out = new DataOutputStream(socket.getOutputStream()))  {
                    String received = in.readUTF();
                    System.out.println("Received frame: " + received);
                    String corrected = correctSingleBitError(received, GENERATOR);
                    if (corrected == null)  {
                        System.out.println("Error detected; no single-bit correction candidate found.");
                        out.writeUTF("Error detected. Could not correct as a single-bit error.");
                    } else  {
                        String data = corrected.substring(0, corrected.length() - GENERATOR.length() + 1);
                        String message = "" + (char) Integer.parseInt(data, 2);
                        System.out.println(corrected.equals(received) ? "No error detected." : "Single-bit error detected and corrected.");
                        System.out.println("Corrected frame: " + corrected);
                        System.out.println("Recovered ASCII: " + message);
                        out.writeUTF("Corrected frame: " + corrected + " | Recovered message: " + message);
                    }
                }
            }
        } else  {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter one ASCII character: ");
            String input = sc.nextLine();
            if (input.length() != 1 || input.charAt(0) > 127)  {
                System.out.println("Enter exactly one ASCII character.");
                return;
            }
            String data = String.format("%8s", Integer.toBinaryString(input.charAt(0))).replace(' ', '0');
            String frame = data + calculateCRC(data, GENERATOR);
            System.out.println("Original data: " + data);
            System.out.println("CRC frame: " + frame);
            System.out.print("Enter error bit position (1-" + frame.length() + ", 0 for no error): ");
            int pos = sc.nextInt();
            if (pos < 0 || pos > frame.length())  {
                System.out.println("Invalid position.");
                return;
            }
            if (pos > 0)  {
                int index = pos - 1;
                frame = frame.substring(0, index) + (frame.charAt(index)=='0'?'1':'0') + frame.substring(index+1);
            }
            String host = args.length >= 2 ? args[1] : "127.0.0.1";
            try (Socket socket = new Socket(host, PORT); DataOutputStream out = new DataOutputStream(socket.getOutputStream()); DataInputStream in = new DataInputStream(socket.getInputStream()))  {
                out.writeUTF(frame);
                System.out.println(in.readUTF());
            }
        }
    }
}
