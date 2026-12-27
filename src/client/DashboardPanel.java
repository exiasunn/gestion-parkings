package client;

import java.awt.BorderLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import common.ParkingService;
import common.ParkingState;

// onglet parkings (A) : tableau de bord, recherche et filtres, actualisation automatique
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int INTERVALLE = 2000; // ms entre deux actualisations

    private final transient ParkingService service;
    private final ParkingTableModel modele = new ParkingTableModel();
    private final JTable table = new JTable(modele);
    private final JTextField champRecherche = new JTextField(15);
    // memes valeurs que le parametre availabilityFilter de searchParkings
    private final JComboBox<String> choixFiltre =
            new JComboBox<>(new String[] {"TOUS", "DISPONIBLES", "COMPLETS"});
    private final JLabel message = new JLabel("Chargement...");

    // utilises seulement dans le thread Swing : pas besoin de synchronized
    private boolean appelEnCours = false;
    private boolean criteresModifies = false;

    public DashboardPanel(ParkingService service) {
        super(new BorderLayout(5, 5));
        this.service = service;

        JPanel haut = new JPanel();
        haut.add(new JLabel("Recherche :"));
        haut.add(champRecherche);
        haut.add(new JLabel("Disponibilite :"));
        haut.add(choixFiltre);
        add(haut, BorderLayout.NORTH);

        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ParkingRenderer rendu = new ParkingRenderer(modele);
        table.setDefaultRenderer(String.class, rendu);
        table.setDefaultRenderer(Integer.class, rendu);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);

        // recherche a chaque caractere tape ou efface
        champRecherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { criteresChanges(); }
            @Override public void removeUpdate(DocumentEvent e) { criteresChanges(); }
            @Override public void changedUpdate(DocumentEvent e) { criteresChanges(); }
        });
        choixFiltre.addActionListener(e -> criteresChanges());

        actualiser(); // premier chargement
        new Timer(INTERVALLE, e -> actualiser()).start(); // javax.swing.Timer : s'execute dans le thread Swing
    }

    private void criteresChanges() {
        criteresModifies = true;
        actualiser();
    }

    // l'appel RMI peut etre lent : il se fait hors du thread Swing, sinon la fenetre se fige
    private void actualiser() {
        if (appelEnCours) {
            return; // un seul appel a la fois ; done() relance si les criteres ont change
        }
        appelEnCours = true;
        criteresModifies = false;

        // lus ici, dans le thread Swing, et non dans doInBackground
        String recherche = champRecherche.getText();
        String filtre = (String) choixFiltre.getSelectedItem();

        new SwingWorker<List<ParkingState>, Void>() {
            // execute dans un thread a part
            @Override
            protected List<ParkingState> doInBackground() throws Exception {
                return service.searchParkings(recherche, filtre);
            }

            // execute dans le thread Swing, une fois l'appel termine
            @Override
            protected void done() {
                appelEnCours = false;
                if (criteresModifies) {
                    actualiser(); // resultat deja perime : on ne l'affiche pas
                    return;
                }
                try {
                    afficher(get());
                } catch (ExecutionException e) { // l'appel RMI a echoue
                    message.setText("Serveur injoignable");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void afficher(List<ParkingState> parkings) {
        // changer les donnees efface la selection : on la retrouve grace a l'identifiant
        int ligne = table.getSelectedRow();
        String idSelectionne = ligne == -1 ? null : modele.getParking(ligne).getParkingId();

        modele.setParkings(parkings);

        for (int i = 0; i < parkings.size(); i++) {
            if (parkings.get(i).getParkingId().equals(idSelectionne)) {
                table.setRowSelectionInterval(i, i);
            }
        }
        message.setText(parkings.isEmpty() ? "Aucun parking trouve" : parkings.size() + " parking(s)");
    }
}
