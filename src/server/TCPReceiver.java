package server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.ServerSocket;
import java.net.Socket;

import common.TcpEventMessage;

//chaque connexion agent est traitée dans un thread séparé
public class TCPReceiver implements Runnable {
	
	private final int port;
	private final ParkingRegistry registry;
	private final Historique historique;
	
	
	
	public TCPReceiver(int port, ParkingRegistry registry, Historique historique) {
		super();
		this.port = port;
		this.registry = registry;
		this.historique = historique;
	}

	@Override
	public void run() {
		// TODO Auto-generated method stub
		//serverSocket attend des connexions sur le port TCP
		try(ServerSocket serverSocket = new ServerSocket(port)){
			System.out.println("TCP - Serveur en écoute sur le port " + port);
			
			while(!Thread.currentThread().isInterrupted()) {
				//accept() est bloquante; le thread attend ici jusqu'à ce qu'un agent se connecte
				Socket socket = serverSocket.accept();
				
				//on crée un nouveau thread pour traiter cet agent
				Thread handler = new Thread(new AgentHandler(socket, registry, historique), "tcp-agent-" + socket.getInetAddress());
				handler.setDaemon(true); //thread daemon s'arrete quand le serveur s'arrête
				handler.start();
			}
		} catch(IOException e) {
			System.err.println("TCP - Erreur serveur : " + e.getMessage());
		}
	}
	
	//classe pour traiter la connexion d'un agent précis
	private static class AgentHandler implements Runnable {
		private final Socket socket;
		private final ParkingRegistry registry;
		private final Historique historique;
		
		public AgentHandler(Socket socket, ParkingRegistry registry, Historique historique) {
			super();
			this.socket = socket;
			this.registry = registry;
			this.historique = historique;
		}
		
		@Override
		public void run() {
			//ObjectInputStream : désérialisation de TcpEventMessage
			try(ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
				//un agent peut envoyer plusieurs événements dans la même connexion
				while(true) {
					TcpEventMessage msg = (TcpEventMessage) ois.readObject();
					System.out.println("TCP - Evenement reçu de " + msg.parkingId + " : " + msg.type + " -> " + msg.details);
					historique.ajouter(msg.parkingId, msg.type, msg.details);
				}
			} catch (EOFException e) {
				//L'agent a fermé la connexion : normal
			} catch (IOException | ClassNotFoundException e) {
				System.err.println("TCP - Connexion fermée : " + e.getMessage());
			} finally {
				try { socket.close(); } catch (IOException ignored) {}
			}
		}
		
		
	}

}
