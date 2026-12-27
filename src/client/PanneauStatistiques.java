package client;

import java.awt.BorderLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import common.AdminService;
import java.nio.channels.InterruptedByTimeoutException;

// onglet statistiques (C) : taux d'occupation actualises + export csv
public class PanneauStatistiques extends JPanel implements Runnable {
    private final AdminService admin;
    private final JTextArea zoneStats = new JTextArea(10, 40);
    private final JLabel messageExport = new JLabel(" ");

    public PanneauStatistiques(AdminService admin) {
        super(new BorderLayout(5, 5));
        this.admin = admin;

        zoneStats.setEditable(false);
        add(new JScrollPane(zoneStats), BorderLayout.CENTER);

        //bouton export + message
        JButton boutonExport = new JButton("Exporter CSV");
        boutonExport.addActionListener(e -> exporter());
        JPanel bas = new JPanel();
        bas.add(boutonExport);
        bas.add(messageExport);
        add(bas, BorderLayout.SOUTH);

        Thread actualisation = new Thread(this, "actualisation-stats");
        actualisation.setDaemon(true);
        actualisation.start();
    }

    @Override
    public void run(){
        try {
            while (!Thread.currentThread().isInterrupted()){
                try {
                    Map<String, Double> stats = admin.getStatistiques(); // appel RMI
                    SwingUtilities.invokeLater(() -> afficher(stats));  
                } catch (RemoteException e) {
                    SwingUtilities.invokeLater(() -> zoneStats.setText("Serveur injoignable"));
                }
                Thread.sleep(2000);
            }
        } catch(InterruptedException e) {
            // thread se termine 
        }
    }

    private void afficher(Map<String, Double> stats) {
        String texte = "";
        for (String id : stats.keySet()) { // keySet : mes cles deja triees par treemap
            texte += id + " : " + String.format("%.1f", stats.get(id)) + " %\n";
        }
        zoneStats.setText(texte);
    }

    private void exporter() {
        File fichier = new File("statistiques.csv");
        try {
            String csv = admin.exporterCsv();
            PrintWriter sortie = new PrintWriter(new FileWriter(fichier));
            sortie.print(csv);
            sortie.close();
            messageExport.setText("Export reussi : " + fichier.getName());
        } catch (IOException e) {
            messageExport.setText("Echec de l'export : " + e.getMessage());
        }
    }

      //temporaire
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        AdminService admin = (AdminService) registry.lookup("AdminService"); // appel reseau : dans main

        // l'interface : construite dans le thread Swing
        SwingUtilities.invokeLater(() -> {
            JFrame fenetre = new JFrame("Statistiques");
            fenetre.add(new PanneauStatistiques(admin));
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}
