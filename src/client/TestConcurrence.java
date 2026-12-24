package client;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import common.Reservation;
import common.ReservationService;

public class TestConcurrence {

	public static void main(String[] args) throws Exception, RemoteException, NotBoundException {
		// TODO Auto-generated method stub
		// TEST deux threads tentent de réserver la même place simultanément
    	Registry registry = LocateRegistry.getRegistry("localhost", 1099);
    	ReservationService service = (ReservationService) registry.lookup("ReservationService");
		Thread t1 = new Thread(() -> {
			try {
				Reservation r = service.reserver("PARKING_01", 3, "alice");
				System.out.println("Thread alice : " + (r != null ? "SUCCES id=" + r.id() : "REFUSE"));
			} catch (Exception e) { e.printStackTrace(); }
		}, "client-alice");
		
		Thread t2 = new Thread(() -> {
			try {
				Reservation r = service.reserver("PARKING_01", 3, "bob");
				System.out.println("Thread bob : " + (r != null ? "SUCCES id=" + r.id() : "REFUSE"));
			} catch (Exception e) { e.printStackTrace(); }
		}, "client-bob");
		
		t1.start();
		t2.start();
		t1.join();
		t2.join();
		
		//résultat attendu : un SUCCES, un REFUSE
	}

}
