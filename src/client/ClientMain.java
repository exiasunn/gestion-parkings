package client;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

import common.HistoryEntry;
import common.Reservation;
import common.ReservationService;

/** Demarre l'interface Swing. Lancement : java -cp out client.ClientMain */
public class ClientMain {
    public static void main(String[] args) throws Exception {
        // TODO A : tableau de bord, recherche et filtres
        // TODO B : reservations et historique
        // TODO C : connexion, alertes, statistiques
    	
    	//B: réservations et histqorique
    	//connexion au registre RMI du serveur
    	//c'est Naming.lookup() c^té client : récupère le stub de ReservationService
    	Registry registry = LocateRegistry.getRegistry("localhost", 1099);
    	ReservationService service = (ReservationService) registry.lookup("ReservationService");
    	
    	// TEST reserver
    	Reservation r1 = service.reserver("PARKING_01", 5, "zineb");
    	System.out.println("Réservation : " + r1);
    	
    	//Deuxieme tentative de réservation sur la même place; doit retourner null (double réservation bloquée)
    	Reservation r2 = service.reserver("PARKING_01", 5, "sarah");
    	System.out.println("Double réservation (null) : " + r2);
    	
    	// TEST liberer
    	Reservation r3 = service.reserver("PARKING_01", 10, "charlie");
    	if (r3 != null) {
    		boolean lib = service.liberer("PARKING_01", 10);
        	System.out.println("Libération : " + lib);
    	}
    	
    	// Historique
    	List<HistoryEntry> hist = service.getHistorique();
    	System.out.println("\n===Historique===");
    	hist.forEach(e -> System.out.println(e.date() + " | " + e.type() + " | " + e.description()));
    	
    	//Liste reservations actives
    	List<Reservation> reservations = service.getReservations();
    	reservations.forEach(System.out::println);
    	
        System.out.println("Client : structure en place, rien n'est encore implemente.");
    }
}
