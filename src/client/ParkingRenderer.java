package client;

import java.awt.Color;
import java.awt.Component;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import common.ParkingState;

// couleur des lignes du tableau de bord (A) : gris = agent inactif, rouge = parking complet
public class ParkingRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    private static final Color INACTIF = new Color(210, 210, 210);
    private static final Color COMPLET = new Color(255, 190, 190);

    private final ParkingTableModel modele;

    public ParkingRenderer(ParkingTableModel modele) {
        this.modele = modele;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selectionne,
                                                   boolean focus, int ligne, int colonne) {
        super.getTableCellRendererComponent(table, valeur, selectionne, focus, ligne, colonne);
        setHorizontalAlignment(valeur instanceof Integer ? SwingConstants.RIGHT : SwingConstants.LEFT);

        if (!selectionne) { // une ligne selectionnee garde la couleur de selection
            setBackground(couleur(modele.getParking(ligne), table));
        }
        return this;
    }

    // inactif passe avant complet : ses donnees ne sont plus a jour
    private static Color couleur(ParkingState p, JTable table) {
        if (!p.isActif()) return INACTIF;
        if (p.getAvailablePlaces() == 0) return COMPLET;
        return table.getBackground();
    }
}
