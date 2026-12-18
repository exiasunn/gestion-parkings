package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

/** Service RMI de C. */
public interface AdminService extends Remote {
    /** Renvoie le role de l'utilisateur, ou null si l'identifiant ou le mot de passe est faux. */
    Role login(String utilisateur, String motDePasse) throws RemoteException;

    List<Alert> getAlertes() throws RemoteException;

    /** Taux d'occupation en pourcentage, par identifiant de parking. */
    Map<String, Double> getStatistiques() throws RemoteException;

    /** Renvoie les statistiques sous forme de texte CSV. */
    String exporterCsv() throws RemoteException;
}
