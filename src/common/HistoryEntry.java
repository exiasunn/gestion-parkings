package common;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Ligne d'historique : entree, sortie, reservation ou evenement important. */
public record HistoryEntry(LocalDateTime date, String parkingId, String type, String description)
        implements Serializable { }
