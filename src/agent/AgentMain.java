package agent;

import common.AppConfig;

import java.io.ObjectInputFilter.Config;
import java.net.InetAddress;

import agent.ParkingSimulator;

// Demarre un agent 

public class AgentMain {
    public static void main(String[] args) throws Exception {
        String chemin = args.length > 0 ? args[0] : "config/agent.properties";
        AppConfig config = new AppConfig(chemin);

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

        new Thread(simulateur, "simulation").start();
        new Thread(envoiUdp, "envoi-udp").start();

    }
}
