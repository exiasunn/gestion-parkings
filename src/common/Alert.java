package common;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Alerte : seuil d'occupation depasse ou agent inactif. */
public record Alert(LocalDateTime date, String parkingId, String message)
        implements Serializable { }
