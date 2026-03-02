import java.net.*;
import java.io.*;

public class UDPFileServer {
    private static final int PORT = 9876;
    private static final int BUFFER_SIZE = 4096;

    public static void main(String[] args) {
        UdpServer server = new UdpServer(PORT, BUFFER_SIZE);
        server.start();
    }
}

class UdpServer {
    private final int port;
    private final int bufferSize;

    public UdpServer(int port, int bufferSize) {
        this.port = port;
        this.bufferSize = bufferSize;
    }

    public void start() {
        Logger.log("Servidor UDP iniciado en puerto " + port);
        try (DatagramSocket socket = new DatagramSocket(port)) {
            byte[] receiveBuffer = new byte[bufferSize];
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            while (true) {
                handleTransfer(socket, receivePacket);
            }
        } catch (Exception e) {
            Logger.log("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleTransfer(DatagramSocket socket, DatagramPacket receivePacket) throws IOException {
        // Espera el encabezado: nombreArchivo:ipDestino:puertoDestino
        socket.receive(receivePacket);
        String header = new String(receivePacket.getData(), 0, receivePacket.getLength());
        String[] headerParts = header.split(":");
        if (headerParts.length != 3) {
            Logger.log("Encabezado inválido recibido de " + receivePacket.getAddress() + ":" + receivePacket.getPort());
            return;
        }
        String fileName = headerParts[0];
        String clientBAddress = headerParts[1];
        int clientBPort = Integer.parseInt(headerParts[2]);
        long startTime = System.currentTimeMillis();
        Logger.log("Recibiendo archivo '" + fileName + "' para reenviar a " + clientBAddress + ":" + clientBPort + " (de " + receivePacket.getAddress() + ":" + receivePacket.getPort() + ")");

        // Recibe el archivo
        ByteArrayOutputStream fileBuffer = new ByteArrayOutputStream();
        while (true) {
            socket.receive(receivePacket);
            String check = new String(receivePacket.getData(), 0, receivePacket.getLength());
            if (check.equals("EOF")) {
                Logger.log("Archivo recibido completo. Reenviando a cliente B...");
                break;
            }
            fileBuffer.write(receivePacket.getData(), 0, receivePacket.getLength());
        }
        byte[] fileData = fileBuffer.toByteArray();
        Logger.log("Tamaño del archivo recibido: " + fileData.length + " bytes");

        // Reenvía el archivo a cliente B
        InetAddress clientBInet = InetAddress.getByName(clientBAddress);
        // Enviar el nombre del archivo primero
        DatagramPacket namePacket = new DatagramPacket(fileName.getBytes(), fileName.length(), clientBInet, clientBPort);
        socket.send(namePacket);
        for (int i = 0; i < fileData.length; i += bufferSize) {
            int len = Math.min(bufferSize, fileData.length - i);
            DatagramPacket sendPacket = new DatagramPacket(fileData, i, len, clientBInet, clientBPort);
            socket.send(sendPacket);
        }
        // Envía EOF
        DatagramPacket eofPacket = new DatagramPacket("EOF".getBytes(), 3, clientBInet, clientBPort);
        socket.send(eofPacket);
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        Logger.log("Archivo reenviado correctamente a cliente B. Tiempo total: " + duration + " ms");
    }
}