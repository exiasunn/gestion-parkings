package client;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import common.ParkingService;
import common.ParkingState;
import common.Reservation;
import common.ReservationService;

// test du service de reservation : regles, droits, puis 1000 demandes simultanees
// Avant : demarrer le serveur et au moins un agent. Les reservations du test sont liberees a la fin.
public class TestReservations {
    private static final int DEMANDES = 1000;
    private static final int PLACES = 50;
    private static final int THREADS = 20;

    private static boolean toutOk = true;

    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        ReservationService service = (ReservationService) registry.lookup("ReservationService");
        ParkingService parkings = (ParkingService) registry.lookup("ParkingService");

        // le parking actif qui a le plus de places libres
        ParkingState choisi = null;
        for (ParkingState p : parkings.getParkings()) {
            if (p.isActif() && (choisi == null || p.getAvailablePlaces() > choisi.getAvailablePlaces())) {
                choisi = p;
            }
        }
        if (choisi == null || choisi.getAvailablePlaces() < 2 || !service.getReservations().isEmpty()) {
            System.out.println("Il faut un parking actif avec des places libres, et aucune reservation en cours");
            System.exit(1);
        }
        String id = choisi.getParkingId();
        System.out.println("Parking utilise : " + id + ", " + choisi.getAvailablePlaces() + " places libres");

        Reservation r = service.reserver(id, 1, "user");
        verifier("reserver une place libre", r != null);
        verifier("meme place refusee", service.reserver(id, 1, "alice") == null);
        verifier("place 0 refusee", service.reserver(id, 0, "user") == null);
        verifier("place trop grande refusee", service.reserver(id, choisi.getTotalPlaces() + 1, "user") == null);
        verifier("parking inconnu refuse", service.reserver("INCONNU", 1, "user") == null);
        verifier("annuler par un autre utilisateur refuse", !service.annuler(r.id(), "alice"));
        verifier("liberer par un autre utilisateur refuse", !service.liberer(id, 1, "alice"));
        verifier("annuler par le proprietaire", service.annuler(r.id(), "user"));
        verifier("annuler deux fois refuse", !service.annuler(r.id(), "user"));
        verifier("place de nouveau reservable", service.reserver(id, 1, "user") != null);
        verifier("liberer par un administrateur", service.liberer(id, 1, "admin"));

        testerCharge(service, id);

        System.out.println(toutOk ? "TOUS LES TESTS PASSENT" : "AU MOINS UN TEST ECHOUE");
        System.exit(toutOk ? 0 : 1);
    }

    private static void testerCharge(ReservationService service, String id) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        List<Future<Reservation>> reponses = new ArrayList<>();
        for (int i = 0; i < DEMANDES; i++) {
            int place = i % PLACES + 1;
            reponses.add(pool.submit(() -> service.reserver(id, place, "charge")));
        }

        int[] accepteesParPlace = new int[PLACES + 1];
        int acceptees = 0;
        for (Future<Reservation> f : reponses) {
            Reservation r = f.get();
            if (r != null) {
                accepteesParPlace[r.numeroPlace()]++;
                acceptees++;
            }
        }
        pool.shutdown();

        boolean doublon = false;
        for (int place = 1; place <= PLACES; place++) {
            doublon |= accepteesParPlace[place] > 1;
        }
        System.out.println(DEMANDES + " demandes sur " + PLACES + " places : " + acceptees + " acceptees");
        verifier("aucune place attribuee deux fois", !doublon && acceptees > 0);
        verifier("la liste du serveur correspond", service.getReservations().size() == acceptees);

        for (int place = 1; place <= PLACES; place++) {
            service.liberer(id, place, "charge");
        }
        verifier("tout est libere a la fin", service.getReservations().isEmpty());
    }

    private static void verifier(String nom, boolean ok) {
        toutOk &= ok;
        System.out.println((ok ? "OK     " : "ECHEC  ") + nom);
    }
}
