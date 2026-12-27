package client;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import common.AdminService;
import common.Role;

// fenetre principale : un onglet par partie (A, B, C)
public class FenetrePrincipale extends JFrame{
    public FenetrePrincipale(AdminService admin, Role role) {
        super("Gestion des parkings - " + role);

        JTabbedPane onglets = new JTabbedPane();

        //TODO : A et B
        onglets.addTab("Parkings", new JLabel("Onglet de A : a venir", SwingConstants.CENTER));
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
