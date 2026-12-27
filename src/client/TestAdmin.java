package client;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.io.FileWriter;
import java.io.PrintWriter;

import common.AdminService;
import common.Alert;

// test du service RMI (C) : affiche les alertes du server
public class TestAdmin {
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        AdminService admin = (AdminService) registry.lookup("AdminService");

        List<Alert> alertes = admin.getAlertes();
        System.out.println(alertes.size() + " alertes :");
        for (Alert a : alertes){
            System.out.println(a.date() + " | " + a.parkingId() + " | " + a.message());
        }
        System.out.println("admin/admin : " + admin.login("admin", "admin"));
        System.out.println("user/user   : " + admin.login("user", "user"));
        System.out.println("admin/null  : " + admin.login("admin", "null"));

        System.out.println("statistiques : " + admin.getStatistiques());

        String csv = admin.exporterCsv();
        PrintWriter fichier = new PrintWriter(new FileWriter("statistiques.csv"));
        fichier.print(csv);
        fichier.close(); 
        System.out.println("export ecrit dans statistiques.csv :");
        System.out.print(csv);
    }
}
