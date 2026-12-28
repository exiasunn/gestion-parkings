package server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import common.HistoryEntry;
import common.ParkingState;
import common.Reservation;
import common.ReservationService;

public class ReservationServiceImpl extends UnicastRemoteObject implements ReservationService{
	
	//AtomicInteger : compteur thread-safe pour les IDs de réservations
	private final AtomicInteger nextId = new AtomicInteger(1);
	
	// ConcurrentHashMap: Map thread-safe pour stocker les réservations actives
	// clé = (parkingId + numero deplace) garantit l'unicité par place
	private final Map<String, Reservation> reservationsParPlace = new ConcurrentHashMap<>();
	
	// Map id; réservation pour les lookups par ID (annulation)
	private final Map<Integer, Reservation> reservationsParId = new ConcurrentHashMap<>();
	
	private final ParkingRegistry registry;
	private final Historique historique;
	
	public ReservationServiceImpl(ParkingRegistry registry, Historique historique) throws RemoteException {
		super();
		this.registry = registry;
		this.historique = historique;
	}
	
	@Override
	public Reservation reserver(String parkingId, int numeroPlace, String utilisateur) throws RemoteException {
		//Verification de disponibilité
		ParkingState etat = registry.get(parkingId);
		if (etat == null) return null; //parking inconnu
		
		//la clé unique de la place : empêche deux réservations sur la même place
		String cle = parkingId + "-" + numeroPlace;
		
		//section critique: deux clients RMI peuvent appeler reserver() en même temps
		synchronized (reservationsParPlace) {
			if (reservationsParPlace.containsKey(cle)) {
				return null; //place déjà réservé
			}
			if (numeroPlace < 1 || numeroPlace > etat.getTotalPlaces()) {
				return null; //Place inexistante
			}
			
			//disponibilité: agent actif et encore des places libres non réservées
			long dejaReservees = reservationsParPlace.values().stream().filter(x -> x.parkingId().equals(parkingId)).count();
			if (!etat.isActif() || dejaReservees >= etat.getAvailablePlaces()) {
				return null;
			}
			
			int id = nextId.getAndIncrement();
			Reservation r = new Reservation(id, parkingId, numeroPlace, utilisateur);
			reservationsParPlace.put(cle,r);
			reservationsParId.put(id, r);
			
			historique.ajouter(parkingId, "RESERVATION", "Place " + numeroPlace + " reservée par " + utilisateur + " (id=" + id + ")");
			return r;
		}
	}
	
	@Override
	public boolean annuler(int reservationId, String utilisateur) throws RemoteException {
		//synchronized pour cohérence entre les deux Maps
		synchronized (reservationsParPlace) {
			Reservation r = reservationsParId.get(reservationId);
			if (r==null || !peutModifier(r, utilisateur)) return false;
			reservationsParId.remove(reservationId);
			String cle = r.parkingId() + "-" + r.numeroPlace();
			reservationsParPlace.remove(cle);
			historique.ajouter(r.parkingId(), "ANNULATION", "Reservation id=" + reservationId + " annulée par " + utilisateur);
			return true;
		}
	}
	
	@Override
	public boolean liberer(String parkingId, int numeroPlace, String utilisateur) throws RemoteException {
		String cle = parkingId + "-" + numeroPlace;
		synchronized (reservationsParPlace) {
			Reservation r = reservationsParPlace.get(cle);
			if (r==null || !peutModifier(r, utilisateur)) return false;
			reservationsParPlace.remove(cle);
			reservationsParId.remove(r.id());
			historique.ajouter(parkingId, "PLACE_LIBEREE", "Place " + numeroPlace + " liberée par " + utilisateur);
			return true;
		}
	}
	
	//seul le propriétaire ou un administrateur peut annuler ou libérer
	private static boolean peutModifier(Reservation r, String utilisateur) {
		return r.utilisateur().equals(utilisateur) || Comptes.estAdministrateur(utilisateur);
	}
	
	@Override
	public List<Reservation> getReservations() throws RemoteException {
		//on renvoie une copie au client
		return new ArrayList<>(reservationsParId.values());
	}
	
	@Override
	public List<HistoryEntry> getHistorique() throws RemoteException {
		return historique.getTout();
	}
}
