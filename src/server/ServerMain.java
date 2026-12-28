package server;

import common.AppConfig;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/** Demarre le serveur central. Lancement : java -cp out server.ServerMain */
public class ServerMain {
    public static void main(String[] args) throws RemoteException {
    	AppConfig config = new AppConfig("config/server.properties");
    	
        ParkingRegistry registry = new ParkingRegistry();
        Historique historique = new Historique();

        // Partie C : thread de surveillance, AdminService
        int delai = config.getInt("inactivite.delai", 10); // valeure de config/server.properties
        int seuil = config.getInt("alerte.seuil", 90);
        int repetition = config.getInt("alerte.repetition", 60);
        Surveillance surveillance = new Surveillance(registry, delai, seuil, repetition, historique);
        Thread surveillanceThread = new Thread(surveillance, "surveillance");
        surveillanceThread.setDaemon(true);
        surveillanceThread.start();

        //Partie B: Serveur TCP + RMI
        //Démarrer le récepteur TCP dans un thread daemon
        int tcpPort = config.getInt("tcp.port", 9877);
        Thread tcpThread = new Thread(new TCPReceiver(tcpPort, historique), "tcp-receiver");
        tcpThread.setDaemon(true);
        tcpThread.start();
        
        //Partie A: recepteur UDP
        int udpPort = config.getInt("udp.port", 9876);
        Thread udpThread = new Thread(new UdpReceiver(udpPort, registry, historique), "udp-receiver");
        udpThread.setDaemon(true);
        udpThread.start();

        //créer le registre RMI
        //LocateRegistry.createRegistry() : démarre rmiregistry en interne (service de noms)
        int rmiPort = config.getInt("rmi.port", 1099);
        Registry rmiRegistry = LocateRegistry.createRegistry(rmiPort);
        
        //Instancier et enregister ReservationServiceImpl
        //extends UnicastRemoteObject; objet exposé via RMI
        ReservationServiceImpl reservationService = new ReservationServiceImpl(registry, historique);
        rmiRegistry.rebind("ReservationService", reservationService);
        System.out.println("RMI - ReservationService enregistré sur le port " + rmiPort);

        //Partie A: consultation et recherche des parkings
        rmiRegistry.rebind("ParkingService", new ParkingServiceImpl(registry));
        System.out.println("RMI - ParkingService enregistré sur le port " + rmiPort);
        
        // Partie C : service RMI d'administration
        AdminServiceImpl adminService = new AdminServiceImpl(registry, surveillance);
        rmiRegistry.rebind("AdminService", adminService);
        System.out.println("RMI - AdminService enregistré sur le port "+ rmiPort);

        
        System.out.println("Serveur : pret.");
    }
}
