package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/** Service RMI de B. */
public interface ReservationService extends Remote {
    /** Renvoie la reservation, ou null si la place n'est pas disponible. */
    Reservation reserver(String parkingId, int numeroPlace, String utilisateur) throws RemoteException;

    /**
     * Annule une reservation. Renvoie false si elle n'existe pas, ou si l'utilisateur
     * n'est ni son proprietaire ni un administrateur.
     */
    boolean annuler(int reservationId, String utilisateur) throws RemoteException;

    /** Libere une place reservee. Memes droits que annuler. */
    boolean liberer(String parkingId, int numeroPlace, String utilisateur) throws RemoteException;

    List<Reservation> getReservations() throws RemoteException;

    List<HistoryEntry> getHistorique() throws RemoteException;
}
