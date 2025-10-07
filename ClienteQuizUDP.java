import java.net.*;
import java.util.Scanner;

public class ClienteQuizUDP {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(); // Porta automática
        Scanner scanner = new Scanner(System.in);

        int portaServidor = 9876;
        InetAddress enderecoServidor = InetAddress.getByName("192.168.1.32"); // IP do servidor (local ou público)

        // 1️⃣ Enviar registro inicial ao servidor
        String registro = "REGISTRO";
        byte[] dadosRegistro = registro.getBytes();
        DatagramPacket pacoteRegistro = new DatagramPacket(dadosRegistro, dadosRegistro.length, enderecoServidor, portaServidor);
        socket.send(pacoteRegistro);

        System.out.println("Registrado no servidor. Aguardando perguntas...");

        while (true) {
            // Receber pergunta do servidor
            byte[] buffer = new byte[1024];
            DatagramPacket pacotePergunta = new DatagramPacket(buffer, buffer.length);
            socket.receive(pacotePergunta);

            String pergunta = new String(pacotePergunta.getData(), 0, pacotePergunta.getLength());
            System.out.println("Pergunta: " + pergunta);

            System.out.print("Sua resposta: ");
            String resposta = scanner.nextLine();

            // Enviar resposta ao servidor
            byte[] dadosResposta = resposta.getBytes();
            DatagramPacket pacoteResposta = new DatagramPacket(dadosResposta, dadosResposta.length, enderecoServidor, portaServidor);
            socket.send(pacoteResposta);

            // Receber feedback do servidor
            byte[] bufferFeedback = new byte[1024];
            DatagramPacket pacoteFeedback = new DatagramPacket(bufferFeedback, bufferFeedback.length);
            socket.receive(pacoteFeedback);

            String feedback = new String(pacoteFeedback.getData(), 0, pacoteFeedback.getLength());
            System.out.println(feedback + "\n");
        }
    }
}
