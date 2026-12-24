package agent;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import common.TcpEventMessage;

//envoi d'un événement ponctuel au serveur
public class TcpEventSender implements Runnable {
	
	private final String serverHost;
	private final int serverPort;
	private final TcpEventMessage message;
	
	public TcpEventSender(String serverHost, int serverPort, TcpEventMessage message) {
		super();
		this.serverHost = serverHost;
		this.serverPort = serverPort;
		this.message = message;
	}

	//méthode utilitaire pour construire un message d'evenement
	public static TcpEventMessage buildMessage(String parkingId, String type, String details) {
		TcpEventMessage msg = new TcpEventMessage();
		msg.parkingId = parkingId;
		msg.type = type;
		msg.details = details;
		msg.timestamp = DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now().withNano(0));
		return msg;
	}
	
	@Override
	public void run() {
		// TODO Auto-generated method stub
		// new Socket() : côté client, crée une connexion TCP vers le serveur
		try (Socket socket = new Socket(serverHost, serverPort);
			ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
			//Sérialisation de TcpEventMessage
			oos.writeObject(message);
			oos.flush();
			System.out.println("TCP - Evénement envoyé : " + message.type + " -> " + message.details);
		} catch (IOException e) {
			System.err.println("TCP - Echec envoi événement : " + e.getMessage());
		}
 
	}

}
