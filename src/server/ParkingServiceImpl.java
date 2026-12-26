package server;

import common.ParkingService;
import common.ParkingState;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// service RMI de A : consultation et recherche des parkings
public class ParkingServiceImpl extends UnicastRemoteObject implements ParkingService {
    private static final long serialVersionUID = 1L;

    private final transient ParkingRegistry registry;

    public ParkingServiceImpl(ParkingRegistry registry) throws RemoteException {
        this.registry = registry;
    }

    @Override
    public List<ParkingState> getParkings() throws RemoteException {
        return searchParkings("", "TOUS");
    }

    // renvoie null si le parking est inconnu
    @Override
    public ParkingState getParkingById(String parkingId) throws RemoteException {
        return parkingId == null ? null : registry.get(parkingId);
    }

    // query : partie de l'identifiant ou de la localisation, sans tenir compte de la casse
    // availabilityFilter : TOUS, DISPONIBLES ou COMPLETS (null = TOUS)
    @Override
    public List<ParkingState> searchParkings(String query, String availabilityFilter) throws RemoteException {
        String texte = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String filtre = availabilityFilter == null ? "TOUS" : availabilityFilter;

        return registry.getTous().stream()
                .filter(p -> p.getParkingId().toLowerCase(Locale.ROOT).contains(texte)
                        || p.getLocalisation().toLowerCase(Locale.ROOT).contains(texte))
                .filter(p -> correspond(p, filtre))
                .sorted(Comparator.comparing(ParkingState::getParkingId))
                .collect(Collectors.toList());
    }

    private static boolean correspond(ParkingState p, String filtre) {
        switch (filtre) {
            case "TOUS": return true;
            case "DISPONIBLES": return p.getAvailablePlaces() > 0;
            case "COMPLETS": return p.getAvailablePlaces() == 0;
            default: throw new IllegalArgumentException("filtre inconnu : " + filtre);
        }
    }
}
