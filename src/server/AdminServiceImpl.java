package server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import common.AdminService;
import common.Alert;
import common.Role;
import common.ParkingState;

// service RMI (C) : connexion, alertes, statistiques
public class AdminServiceImpl extends UnicastRemoteObject implements AdminService {
    private final ParkingRegistry registry;
    private final Surveillance surveillance;

    public AdminServiceImpl(ParkingRegistry registry, Surveillance surveillance) throws RemoteException {
        super(); //objet joignable a distance
        this.registry = registry;
        this.surveillance = surveillance;
    }

    @Override
    public List<Alert> getAlertes() throws RemoteException {
        return surveillance.getAlertes(); //copie (protegee par synchronized)
    }

    @Override
    public Role login(String utilisateur, String motDePasse) throws RemoteException {
        // deux comptes ecrits en dur (authentification simple)
        if("admin".equals(utilisateur) && "admin".equals(motDePasse)) {
            return Role.ADMINISTRATEUR;
        }
        if("user".equals(utilisateur) && "user".equals(motDePasse)) {
            return Role.UTILISATEUR;
        }
        return null; // authentification echouee
    }

    @Override
    public Map<String, Double> getStatistiques() throws RemoteException {
        Map<String, Double> stats = new TreeMap<>(); // trie par parking id
        for (ParkingState p : registry.getTous()) {
            stats.put(p.getParkingId(), p.getTauxOccupation());
        }
        return stats;
    }

    @Override
    public String exporterCsv() throws RemoteException {
        String csv = "parkingId;localisation;totalPlaces;occupees;disponibles;taux\n"; //en-tete
        for (ParkingState p : registry.getTous()) {
            csv += p.getParkingId() + ";"
                 + p.getLocalisation() + ";"
                 + p.getTotalPlaces() + ";"
                 + p.getOccupiedPlaces() + ";"
                 + p.getAvailablePlaces() + ";"
                 + p.getTauxOccupation() + "\n";
        }
        return csv;
    }
}
