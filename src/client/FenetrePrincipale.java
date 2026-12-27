package client;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import common.AdminService;
import common.ParkingService;
import common.Role;

// fenetre principale : un onglet par partie (A, B, C)
public class FenetrePrincipale extends JFrame{
    public FenetrePrincipale(AdminService admin, ParkingService parkings, Role role) {
        super("Gestion des parkings - " + role);
        setIconImage(new ImageIcon("images/icone.png").getImage());

        JTabbedPane onglets = new JTabbedPane();

        //Partie A : tableau de bord
        onglets.addTab("Parkings", new DashboardPanel(parkings));

        //TODO : B
        onglets.addTab("Reservations", new JLabel("Onglet de B : a venir", SwingConstants.CENTER));

        //Partie C : admin seulement
        if(role == Role.ADMINISTRATEUR) {
            onglets.addTab("Alertes", new PanneauAlertes(admin));
            onglets.addTab("Statistiques", new PanneauStatistiques(admin));
        }

        add(onglets);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 450); // taille fixe : ne depend pas du contenu des onglets
        setLocationRelativeTo(null);
    }
}
