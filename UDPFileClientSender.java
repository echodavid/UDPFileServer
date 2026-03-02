import java.net.*;
import java.io.*;
import java.util.Scanner;

public class UDPFileClientSender {
    private static final int BUFFER_SIZE = 4096;

    public static void main(String[] args) {
        UdpSender sender = new UdpSender(BUFFER_SIZE);
        sender.run();
    }
}

class UdpSender {
    private final int bufferSize;

    public UdpSender(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        System.out.println("CWD: " + System.getProperty("user.dir"));
        System.out.print("IP del servidor: ");
        String serverIp = sc.nextLine();
        System.out.print("Puerto del servidor: ");
        int serverPort = Integer.parseInt(sc.nextLine());
        System.out.print("IP del cliente receptor: ");
        String destIp = sc.nextLine();
        System.out.print("Puerto del cliente receptor: ");
        int destPort = Integer.parseInt(sc.nextLine());
        System.out.print("Ruta del archivo a enviar: ");
        String filePath = sc.nextLine();

        sendFile(serverIp, serverPort, destIp, destPort, filePath);
    }

    private void sendFile(String serverIp, int serverPort, String destIp, int destPort, String filePath) {
        try (DatagramSocket socket = new DatagramSocket()) {
            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println("Archivo no encontrado: " + filePath);
                return;
            }
            long fileSize = file.length();
            System.out.println("Enviando archivo '" + file.getName() + "' de " + fileSize + " bytes...");

            // Enviar encabezado: nombreArchivo:ipDestino:puertoDestino
            String header = file.getName() + ":" + destIp + ":" + destPort;
            DatagramPacket headerPacket = new DatagramPacket(header.getBytes(), header.length(), InetAddress.getByName(serverIp), serverPort);
            socket.send(headerPacket);

            // Enviar archivo en fragmentos
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[bufferSize];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    DatagramPacket packet = new DatagramPacket(buffer, bytesRead, InetAddress.getByName(serverIp), serverPort);
                    socket.send(packet);
                }
            }
            // Enviar EOF
            DatagramPacket eofPacket = new DatagramPacket("EOF".getBytes(), 3, InetAddress.getByName(serverIp), serverPort);
            socket.send(eofPacket);
            System.out.println("Archivo enviado correctamente al servidor.");
        } catch (Exception e) {
            System.out.println("Error al enviar archivo: " + e.getMessage());
            e.printStackTrace();
        }
    }
}