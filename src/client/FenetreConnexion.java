package client;

import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import common.AdminService;
import common.ParkingService;
import common.Role;

// ecran de connexion (C)
public class FenetreConnexion extends JFrame{
    private final AdminService admin;
    private final ParkingService parkings; // transmis a la fenetre principale
    private final JTextField champUtilisateur = new JTextField(15);
    private final JPasswordField champMotDePasse = new JPasswordField(15);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

     public FenetreConnexion(AdminService admin, ParkingService parkings) {
        super("Connexion");
        this.admin = admin;
        this.parkings = parkings;

        // logo : chemin relatif, lancer le client depuis la racine du projet
        setIconImage(new ImageIcon("images/icone.png").getImage());
        JLabel logo = new JLabel(new ImageIcon("images/logo.png"));

        // libelles + champs : une grille de 2 lignes, 2 colonnes
        JPanel formulaire = new JPanel(new GridLayout(2, 2, 5, 5));
        formulaire.add(new JLabel("Utilisateur :", SwingConstants.RIGHT));
        formulaire.add(champUtilisateur);
        formulaire.add(new JLabel("Mot de passe :", SwingConstants.RIGHT));
        formulaire.add(champMotDePasse);

        // bouton seul dans un JPanel (FlowLayout) : il garde sa taille naturelle
        JButton boutonConnexion = new JButton("Se connecter");
        boutonConnexion.addActionListener(e -> seConnecter()); // au clic : seConnecter()
        getRootPane().setDefaultButton(boutonConnexion); // la touche Entree valide
        JPanel panneauBouton = new JPanel();
        panneauBouton.add(boutonConnexion);

        // assemblage, avec une marge de 10 px tout autour
        JPanel contenu = new JPanel(new BorderLayout(5, 5));
        contenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenu.add(logo, BorderLayout.NORTH);
        contenu.add(formulaire, BorderLayout.CENTER);
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(panneauBouton, BorderLayout.CENTER);
        bas.add(message, BorderLayout.SOUTH);
        contenu.add(bas, BorderLayout.SOUTH);

        // GridBagLayout : le bloc reste centre, a sa taille naturelle, meme si la fenetre est agrandie
        JPanel fond = new JPanel(new GridBagLayout());
        fond.add(contenu);
        add(fond);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();                      // taille adaptee au contenu
        setMinimumSize(getSize());
        setLocationRelativeTo(null); // fenetre centree
    }

    private void seConnecter() {
        String utilisateur = champUtilisateur.getText();
        String motDePasse = new String(champMotDePasse.getPassword());
        try {
            Role role = admin.login(utilisateur, motDePasse);
            if (role == null) {
                message.setText("Identifiants incorrects");
            } else {
                new FenetrePrincipale(admin, parkings, role, utilisateur).setVisible(true);
                dispose();
            }
        } catch(RemoteException e) {
            message.setText("Serveur injoignable");
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on"); // texte lisse, a regler avant d'utiliser Swing
        try {
            demarrer();
        } catch (RemoteException | NotBoundException e) {
            JOptionPane.showMessageDialog(null, "Serveur injoignable : demarrez d'abord server.ServerMain",
                    "Connexion", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void demarrer() throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        AdminService admin = (AdminService) registry.lookup("AdminService");
        ParkingService parkings = (ParkingService) registry.lookup("ParkingService");

        SwingUtilities.invokeLater(() -> new FenetreConnexion(admin, parkings).setVisible(true));
    }

}
