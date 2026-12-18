package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/** Service RMI de B. */
public interface ReservationService extends Remote {
    /** Renvoie la reservation, ou null si la place n'est pas disponible. */
    Reservation reserver(String parkingId, int numeroPlace, String utilisateur) throws RemoteException;

    /** Annule une reservation. Renvoie false si elle n'existe pas. */
    boolean annuler(int reservationId) throws RemoteException;

    /** Libere une place. Renvoie false si elle n'etait pas reservee. */
    boolean liberer(String parkingId, int numeroPlace) throws RemoteException;

    List<Reservation> getReservations() throws RemoteException;

    List<HistoryEntry> getHistorique() throws RemoteException;
}
