package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/** Service RMI de A. */
public interface ParkingService extends Remote {
    List<ParkingState> getParkings() throws RemoteException;

    ParkingState getParkingById(String parkingId) throws RemoteException;

    List<ParkingState> searchParkings(String query, String availabilityFilter) throws RemoteException;
}
