package server;

/** Demarre le serveur central. Lancement : java -cp out server.ServerMain */
public class ServerMain {
    public static void main(String[] args) {
        ParkingRegistry registry = new ParkingRegistry();

        // TODO A : recepteur UDP, serveur TCP, ParkingService
        // TODO B : ReservationService
        // TODO C : thread de surveillance, AdminService

        System.out.println("Serveur : structure en place, rien n'est encore implemente.");
    }
}
