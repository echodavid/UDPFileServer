import java.net.*;
import java.io.*;

public class UDPFileClientReceiver {
    private static final int BUFFER_SIZE = 4096;

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java UDPFileClientReceiver <puerto>");
            return;
        }
        int port = Integer.parseInt(args[0]);
        UdpReceiver receiver = new UdpReceiver(port, BUFFER_SIZE);
        receiver.start();
    }
}

class UdpReceiver {
    private final int port;
    private final int bufferSize;

    public UdpReceiver(int port, int bufferSize) {
        this.port = port;
        this.bufferSize = bufferSize;
    }

    public void start() {
        try (DatagramSocket socket = new DatagramSocket(port)) {
            System.out.println("Cliente receptor escuchando en puerto " + port + "...");
            while (true) {
                receiveFile(socket);
            }
        } catch (Exception e) {
            System.out.println("Error al recibir archivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void receiveFile(DatagramSocket socket) throws IOException {
        ByteArrayOutputStream fileBuffer = new ByteArrayOutputStream();
        byte[] buffer = new byte[bufferSize];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

        // Recibir el nombre del archivo primero
        socket.receive(packet);
        String fileName = new String(packet.getData(), 0, packet.getLength());
        System.out.println("Recibiendo archivo '" + fileName + "' desde " + packet.getAddress() + ":" + packet.getPort());

        // Recibir el archivo
        while (true) {
            socket.receive(packet);
            String check = new String(packet.getData(), 0, packet.getLength());
            if (check.equals("EOF")) {
                break;
            }
            fileBuffer.write(packet.getData(), 0, packet.getLength());
        }
        byte[] fileData = fileBuffer.toByteArray();

        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            fos.write(fileData);
        }
        System.out.println("Archivo recibido y guardado como '" + fileName + "' (" + fileData.length + " bytes).");
    }
}