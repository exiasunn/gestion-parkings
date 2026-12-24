package agent;

import common.AppConfig;
import common.ParkingState;
import common.TcpEventMessage;

import java.io.ObjectInputFilter.Config;
import java.net.InetAddress;

import agent.ParkingSimulator;

// Demarre un agent 

public class AgentMain {
    public static void main(String[] args) throws Exception {
        String chemin = args.length > 0 ? args[0] : "config/agent.properties";
        AppConfig config = new AppConfig(chemin);
        String serverHost = config.getString("server.host", "localhost");
        int tcpPort = config.getInt("serveur.tcp.port", 9877);
        String parkingId = config.getString("parking.id", "PARKING_01");

        ParkingSimulator simulateur = new ParkingSimulator(
                config.getString("parking.id", "PARKING_01"),
                config.getString("parking.localisation", "Inconnue"),
                config.getInt("parking.places", 100),
                config.getInt("simulation.intervalle", 700));

        UdpSender envoiUdp = new UdpSender(
                simulateur,
                InetAddress.getByName(config.getString("server.host", "localhost")),
                config.getInt("serveur.udp.port", 9876),
                config.getInt("envoi.intervalle", 2) * 1000);

        //thread de surveillance: vérifie périodiquement si le parking est plein
        // et envoi un evenement TCP en cas d'occupation complète
        Thread surveillance = new Thread(() -> {
        	int[] dernierEtat = {-1}; //-1 = inconnu
        	while (!Thread.currentThread().isInterrupted()) {
        		ParkingState etat = simulateur.getEtat();
        		boolean complet = etat.getAvailablePlaces() == 0;
        		
        		//on envoie l'alerte que lorsque l'état change
        		if(complet && dernierEtat[0] != 1) {
        			TcpEventMessage msg = TcpEventSender.buildMessage(parkingId, "OCCUPATION_COMPLETE", "Toutes les " + etat.getTotalPlaces() + " places sont occupées");
        			new Thread(new TcpEventSender(serverHost, tcpPort, msg)).start();
        			dernierEtat[0] = 1;
        		}
        		if (!complet) {
        			dernierEtat[0] = 0;
        		}
        		
        		try {
        			Thread.sleep(3000);
        		} catch (InterruptedException e) {
        			Thread.currentThread().interrupt();
        		}
        	}
        }, "surveillance-tcp");
        
        
        new Thread(simulateur, "simulation").start();
        new Thread(envoiUdp, "envoi-udp").start();
        surveillance.setDaemon(true);
        surveillance.start();

    }
}
