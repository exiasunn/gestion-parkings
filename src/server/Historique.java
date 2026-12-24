package server;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import common.HistoryEntry;

public class Historique {
	private final List<HistoryEntry> entrees = new ArrayList<>();
	
	public synchronized void ajouter(String parkingId, String type, String Description) {
		entrees.add(new HistoryEntry(LocalDateTime.now(), parkingId, type, Description));
	}
	
	public synchronized List<HistoryEntry> getTout() {
		return new ArrayList<>(entrees);
	}
}
