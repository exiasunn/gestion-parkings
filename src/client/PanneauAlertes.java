package client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import common.AdminService;
import common.Alert;

// onglet alertes (C) : liste des alertes, actualisee automatiquement
public class PanneauAlertes extends JPanel implements Runnable {
    private final AdminService admin;
    private final JLabel compteur = new JLabel("Aucune alerte");
    private final JTextArea zoneAlertes = new JTextArea(10, 50);

    public PanneauAlertes(AdminService admin) {
        super(new BorderLayout(5,5));
        this.admin = admin;

        zoneAlertes.setEditable(false); // lecture seule
        add(compteur, BorderLayout.NORTH);
        add(new JScrollPane(zoneAlertes), BorderLayout.CENTER);

        // lance son thread de mise a jour
        Thread actualisation = new Thread(this, "actualisation-alertes");
        actualisation.setDaemon(true);
        actualisation.start();
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()){
                try {
                    List<Alert> alertes = admin.getAlertes(); // appel RMI hors du thread swing
                    SwingUtilities.invokeLater(() -> afficher(alertes));
                } catch (RemoteException e) {
                    SwingUtilities.invokeLater(() -> compteur.setText("Serveur Injoignable"));
                }
                Thread.sleep(2000);
            }
        } catch (InterruptedException e) {
            // thread se termine
        }
    }

    // execute par thread swing
    private void afficher(List<Alert> alertes) {
        String texte = "";
        for (Alert a : alertes) {
            texte += a.date().withNano(0) + " | " + a.parkingId() + " | " + a.message() + "\n";
        }
        zoneAlertes.setText(texte);

        if (alertes.isEmpty()) {
            compteur.setText("Aucune alerte");
            compteur.setForeground(Color.BLACK);
        }else {
            compteur.setText(alertes.size() + " alertes");
            compteur.setForeground(Color.RED);
        }
    }

     //temporaire
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        AdminService admin = (AdminService) registry.lookup("AdminService"); // appel reseau : dans main

        // l'interface : construite dans le thread Swing
        SwingUtilities.invokeLater(() -> {
            JFrame fenetre = new JFrame("Alertes");
            fenetre.add(new PanneauAlertes(admin));
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}
