package client;

import java.awt.GridLayout;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import common.AdminService;
import common.Role;
import java.rmi.registry.LocateRegistry;

// ecran de connexion (C)
public class FenetreConnexion extends JFrame{
    private final AdminService admin;
    private final JTextField champUtilisateur = new JTextField(15);
    private final JPasswordField champMotDePasse = new JPasswordField(15);
    private final JLabel message = new JLabel (" ");

    public FenetreConnexion(AdminService admin){
        super("Connexion");
        this.admin = admin;

        JButton boutonConnexion = new JButton("Se connecter");
        boutonConnexion.addActionListener(e -> seConnecter());

        setLayout(new GridLayout(4, 2, 5, 5)); // grille de 4 lignes, 2 colonnes
        add(new JLabel("Utilisateur :"));
        add(champUtilisateur);
        add(new JLabel("Mot de passe :"));
        add(champMotDePasse);
        add(new JLabel()); // case vide, pour placer le bouton a droite
        add(boutonConnexion);
        add(message);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();                      // taille adaptee au contenu
        setLocationRelativeTo(null); // fenetre centree
    }

    private void seConnecter() {
        String utilisateur = champUtilisateur.getText();
        String motDePasse = new String(champMotDePasse.getPassword());
        try {
            Role role = admin.login(utilisateur, motDePasse);
            if (role == null) {
                message.setText("Idenfiants incorrects");
            } else {
                message.setText("Connecte : " + role);
            }
        } catch(RemoteException e) {
            message.setText("Serveur injoignable");
        }
    }

    // temporaire
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        AdminService admin = (AdminService) registry.lookup("AdminService");
        new FenetreConnexion(admin).setVisible(true);
    }
}
