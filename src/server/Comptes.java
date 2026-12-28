package server;

import java.util.Map;

import common.Role;

// comptes connus du serveur (authentification simple, ecrits en dur)
final class Comptes {
    private record Compte(String motDePasse, Role role) { }

    private static final Map<String, Compte> COMPTES = Map.of(
            "admin", new Compte("admin", Role.ADMINISTRATEUR),
            "user", new Compte("user", Role.UTILISATEUR));

    private Comptes() {
    }

    // renvoie null si l'identifiant ou le mot de passe est faux
    static Role connecter(String utilisateur, String motDePasse) {
        Compte c = utilisateur == null ? null : COMPTES.get(utilisateur);
        return c != null && c.motDePasse().equals(motDePasse) ? c.role() : null;
    }

    static boolean estAdministrateur(String utilisateur) {
        Compte c = utilisateur == null ? null : COMPTES.get(utilisateur);
        return c != null && c.role() == Role.ADMINISTRATEUR;
    }
}
