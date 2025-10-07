import java.net.*;
import java.util.*;

public class ServidorQuizUDP {
    public static void main(String[] args) throws Exception {
        int porta = 9876;
        DatagramSocket socket = new DatagramSocket(porta); // Porta fixa
        Scanner scanner = new Scanner(System.in);

        System.out.println("Servidor iniciado. Aguardando registro do cliente...");

        // Espera pelo registro inicial do cliente
        byte[] bufferRegistro = new byte[1024];
        DatagramPacket pacoteRegistro = new DatagramPacket(bufferRegistro, bufferRegistro.length);
        socket.receive(pacoteRegistro);

        InetAddress enderecoCliente = pacoteRegistro.getAddress();
        int portaCliente = pacoteRegistro.getPort();

        System.out.println("Cliente registrado: " + enderecoCliente.getHostAddress() + ":" + portaCliente);

        // Perguntas e respostas
        String[][] quiz = {
            {"Qual a capital do Brasil?", "brasilia"},
            {"Quanto é 7 x 8?", "56"},
            {"Quem escreveu 'Dom Casmurro'?", "machado de assis"},
            {"Qual o maior planeta do sistema solar?", "jupiter"}
        };

        for (String[] qa : quiz) {
            String pergunta = qa[0];
            String resposta = qa[1];

            // Envia a pergunta ao cliente registrado
            byte[] dadosPergunta = pergunta.getBytes();
            DatagramPacket pacotePergunta = new DatagramPacket(dadosPergunta, dadosPergunta.length, enderecoCliente, portaCliente);
            socket.send(pacotePergunta);
            System.out.println("Pergunta enviada: " + pergunta);

            boolean acertou = false;
            while (!acertou) {
                byte[] buffer = new byte[1024];
                DatagramPacket pacoteResposta = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacoteResposta);

                String respostaCliente = new String(pacoteResposta.getData(), 0, pacoteResposta.getLength()).trim().toLowerCase();

                if (respostaCliente.equals(resposta)) {
                    String msg = "Parabéns! Você acertou!";
                    DatagramPacket pacoteAcerto = new DatagramPacket(msg.getBytes(), msg.length(), pacoteResposta.getAddress(), pacoteResposta.getPort());
                    socket.send(pacoteAcerto);
                    System.out.println("Resposta correta de " + pacoteResposta.getAddress().getHostAddress());
                    acertou = true;
                } else {
                    String msg = "Resposta errada! Tente de novo!";
                    DatagramPacket pacoteErro = new DatagramPacket(msg.getBytes(), msg.length(), pacoteResposta.getAddress(), pacoteResposta.getPort());
                    socket.send(pacoteErro);
                }
            }

            System.out.println("Próxima pergunta em 3 segundos...\n");
            Thread.sleep(3000);
        }

        socket.close();
        scanner.close();
    }
}
