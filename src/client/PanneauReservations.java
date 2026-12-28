package client;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import common.*;


public class PanneauReservations extends JPanel {
	private static final long serialVersionUID =1L;
	
	private final transient ReservationService service;
	private final transient ParkingService parkings;
	private final String utilisateur;
	private final Role role;
	
	
	private final JComboBox<String> choixParking = new JComboBox<>();
	private final JSpinner champPlace = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
	private final DefaultTableModel modeleReservations = modele("Id", "Parking", "Place", "Utilisateur");
	private final DefaultTableModel modeleHistorique = modele("Date", "Parking", "Type", "Description");
    private final JTable tableReservations = new JTable(modeleReservations);
    private final JLabel message = new JLabel(" ");
    private final JComboBox<String> choixHistorique =
            new JComboBox<>(new String[] {"TOUT", "RESERVATIONS", "MOUVEMENTS", "EVENEMENTS"});
    private static final int LIGNES_MAX = 500; // lignes d'historique affichees

    // donnees lues en un seul passage dans le thread de fond
    private record Donnees(List<ParkingState> parkings, List<Reservation> reservations,
                           List<HistoryEntry> historique) { }

    public PanneauReservations(ReservationService service, ParkingService parkings, String utilisateur, Role role) {
        super(new BorderLayout(5, 5));
        this.service = service;
        this.parkings = parkings;
        this.utilisateur = utilisateur;
        this.role = role;

        JPanel haut = new JPanel();
        haut.add(new JLabel("Parking :"));
        haut.add(choixParking);
        haut.add(new JLabel("Place :"));
        haut.add(champPlace);
        JButton reserver = new JButton("Reserver");
        JButton annuler = new JButton("Annuler");
        JButton liberer = new JButton("Liberer");
        haut.add(reserver);
        haut.add(annuler);
        haut.add(liberer);
        add(haut, BorderLayout.NORTH);

        tableReservations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel centre = new JPanel(new GridLayout(2, 1, 5, 5));
        centre.add(defilement(tableReservations, "Reservations actives"));
        JTable tableHistorique = new JTable(modeleHistorique);
        int[] largeurs = {140, 90, 100, 350};
        for (int i = 0; i < largeurs.length; i++) {
            tableHistorique.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        JPanel filtre = new JPanel();
        filtre.add(new JLabel("Afficher :"));
        filtre.add(choixHistorique);
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(filtre, BorderLayout.NORTH);
        bas.add(defilement(tableHistorique, "Historique"), BorderLayout.CENTER);
        centre.add(bas);
        add(centre, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);

        reserver.addActionListener(e -> reserver());
        annuler.addActionListener(e -> surSelection(false));
        liberer.addActionListener(e -> surSelection(true));
        choixHistorique.addActionListener(e -> actualiser());

        actualiser();
        new Timer(2000, e -> actualiser()).start();
    }

    private void reserver() {
        String parking = (String) choixParking.getSelectedItem();
        if (parking == null) {
            message.setText("Aucun parking connu (lancer un agent)");
            return;
        }
        int place = (Integer) champPlace.getValue();
        enArrierePlan(() -> service.reserver(parking, place, utilisateur), r -> {
            message.setText(r == null
                    ? "Refuse : place deja reservee ou inexistante, parking plein ou inactif"
                    : "Place " + place + " reservee (id " + r.id() + ")");
            actualiser();
        });
    }

    // annuler (par identifiant) ou liberer (par parking + place) la ligne choisie
    private void surSelection(boolean liberation) {
        int ligne = tableReservations.getSelectedRow();
        if (ligne == -1) {
            message.setText("Selectionnez une reservation");
            return;
        }
        int id = (Integer) modeleReservations.getValueAt(ligne, 0);
        String parking = (String) modeleReservations.getValueAt(ligne, 1);
        int place = (Integer) modeleReservations.getValueAt(ligne, 2);
        String proprietaire = (String) modeleReservations.getValueAt(ligne, 3);

        if (role != Role.ADMINISTRATEUR && !utilisateur.equals(proprietaire)) {
            message.setText("Cette reservation n'est pas la votre");
            return;
        }
        enArrierePlan(() -> liberation ? service.liberer(parking, place, utilisateur) : service.annuler(id, utilisateur), ok -> {
            message.setText(!ok ? "Reservation introuvable"
                    : liberation ? "Place liberee" : "Reservation annulee");
            actualiser();
        });
    }

    private void actualiser() {
        enArrierePlan(() -> new Donnees(parkings.getParkings(), service.getReservations(),service.getHistorique()), this::afficher);
    }

    private void afficher(Donnees d) {
        for (ParkingState p : d.parkings()) {
            if (((DefaultComboBoxModel<String>) choixParking.getModel()).getIndexOf(p.getParkingId()) == -1) {
                choixParking.addItem(p.getParkingId());
            }
        }

        // on garde la ligne selectionnee malgre le rechargement
        int ligne = tableReservations.getSelectedRow();
        Object id = ligne == -1 ? null : modeleReservations.getValueAt(ligne, 0);
        modeleReservations.setRowCount(0);
        for (Reservation r : d.reservations()) {
            modeleReservations.addRow(new Object[] {r.id(), r.parkingId(), r.numeroPlace(), r.utilisateur()});
            if (Integer.valueOf(r.id()).equals(id)) {
                int derniere = modeleReservations.getRowCount() - 1;
                tableReservations.setRowSelectionInterval(derniere, derniere);
            }
        }

        modeleHistorique.setRowCount(0);
        List<HistoryEntry> h = d.historique();
        String choix = (String) choixHistorique.getSelectedItem();
        // le plus recent en haut
        for (int i = h.size() - 1; i >= 0 && modeleHistorique.getRowCount() < LIGNES_MAX; i--) {
            HistoryEntry e = h.get(i);
            if (!choix.equals("TOUT") && !choix.equals(categorie(e))) {
                continue;
            }
            modeleHistorique.addRow(new Object[] {
                    e.date().withNano(0).toString().replace('T', ' '),
                    e.parkingId(), e.type(), e.description()});
        }
    }

    private static String categorie(HistoryEntry e) {
        switch (e.type()) {
            case "RESERVATION": case "ANNULATION": case "PLACE_LIBEREE": return "RESERVATIONS";
            case "ENTREE": case "SORTIE": return "MOUVEMENTS";
            default: return "EVENEMENTS"; // COMPLET, LIBERATION, ANOMALIE, ALERTE, REPRISE
        }
    }

    // les appels RMI se font hors du thread Swing pour ne pas figer la fenetre
    private <T> void enArrierePlan(Callable<T> appel, Consumer<T> suite) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return appel.call();
            }

            @Override
            protected void done() {
                try {
                    suite.accept(get());
                } catch (ExecutionException e) {
                    message.setText("Serveur injoignable");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    private static JScrollPane defilement(JTable table, String titre) {
        JScrollPane panneau = new JScrollPane(table);
        panneau.setBorder(BorderFactory.createTitledBorder(titre));
        return panneau;
    }
}
