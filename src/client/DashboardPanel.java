package client;

import java.awt.BorderLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;

import common.ParkingService;
import common.ParkingState;

// onglet parkings (A) : tableau de bord
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient ParkingService service;
    private final ParkingTableModel modele = new ParkingTableModel();
    private final JLabel message = new JLabel("Chargement...");
    private final JButton boutonActualiser = new JButton("Actualiser");

    public DashboardPanel(ParkingService service) {
        super(new BorderLayout(5, 5));
        this.service = service;

        JTable table = new JTable(modele);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        boutonActualiser.addActionListener(e -> actualiser());
        JPanel bas = new JPanel();
        bas.add(boutonActualiser);
        bas.add(message);
        add(bas, BorderLayout.SOUTH);

        actualiser(); // premier chargement
    }

    // l'appel RMI peut etre lent : il se fait hors du thread Swing, sinon la fenetre se fige
    private void actualiser() {
        boutonActualiser.setEnabled(false); // un seul appel a la fois

        new SwingWorker<List<ParkingState>, Void>() {
            // execute dans un thread a part
            @Override
            protected List<ParkingState> doInBackground() throws Exception {
                return service.getParkings();
            }

            // execute dans le thread Swing, une fois l'appel termine
            @Override
            protected void done() {
                try {
                    List<ParkingState> parkings = get();
                    modele.setParkings(parkings);
                    message.setText(parkings.size() + " parking(s)");
                } catch (ExecutionException e) { // l'appel RMI a echoue
                    message.setText("Serveur injoignable");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    boutonActualiser.setEnabled(true);
                }
            }
        }.execute();
    }
}
