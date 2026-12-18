package common;

import java.io.Serializable;

/** Reservation d'une place precise d'un parking par un utilisateur. */
public record Reservation(int id, String parkingId, int numeroPlace, String utilisateur)
        implements Serializable { }
