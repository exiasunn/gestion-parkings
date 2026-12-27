package client;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import common.ParkingState;

// modele (MVC) du tableau de bord (A) : une ligne par parking
public class ParkingTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;

    private static final String[] COLONNES = {
        "Identifiant", "Localisation", "Total", "Occupees", "Disponibles", "Taux (%)", "Etat"
    };

    private List<ParkingState> parkings = new ArrayList<>();

    // a appeler dans le thread Swing
    public void setParkings(List<ParkingState> parkings) {
        this.parkings = new ArrayList<>(parkings);
        fireTableDataChanged(); // previent la JTable, qui se redessine
    }

    public ParkingState getParking(int ligne) { return parkings.get(ligne); }

    @Override
    public int getRowCount() { return parkings.size(); }

    @Override
    public int getColumnCount() { return COLONNES.length; }

    @Override
    public String getColumnName(int colonne) { return COLONNES[colonne]; }

    // Integer : la JTable aligne les nombres a droite
    @Override
    public Class<?> getColumnClass(int colonne) {
        return colonne >= 2 && colonne <= 4 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        ParkingState p = parkings.get(ligne);
        switch (colonne) {
            case 0: return p.getParkingId();
            case 1: return p.getLocalisation();
            case 2: return p.getTotalPlaces();
            case 3: return p.getOccupiedPlaces();
            case 4: return p.getAvailablePlaces();
            case 5: return String.format("%.1f", p.getTauxOccupation());
            case 6: return p.isActif() ? "Actif" : "Inactif";
            default: throw new IllegalArgumentException("colonne inconnue : " + colonne);
        }
    }
}
