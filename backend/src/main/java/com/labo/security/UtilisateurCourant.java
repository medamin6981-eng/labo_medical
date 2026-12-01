package com.labo.security;

import com.labo.common.ErreurMetier;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Donne l'utilisateur connecté, lu dans le jeton JWT (claim « sub » = id).
 * Les services s'en servent pour la traçabilité (technicien qui saisit,
 * biologiste qui valide…) et pour le filtrage du portail patient (RG7).
 */
@Component
public class UtilisateurCourant {

    /** Permet au jeu de démonstration d'agir « au nom de » un utilisateur. */
    private static final ThreadLocal<Long> SUBSTITUTION = new ThreadLocal<>();

    private final UtilisateurRepository utilisateurs;

    public UtilisateurCourant(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    /** Id de l'utilisateur connecté, ou vide si aucun (appel système). */
    public Optional<Long> id() {
        if (SUBSTITUTION.get() != null) {
            return Optional.of(SUBSTITUTION.get());
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwt) {
            return Optional.of(Long.valueOf(jwt.getToken().getSubject()));
        }
        return Optional.empty();
    }

    public Optional<Utilisateur> optionnel() {
        return id().flatMap(utilisateurs::findById);
    }

    /** L'utilisateur connecté (erreur 401 si absent ou désactivé). */
    public Utilisateur utilisateur() {
        Utilisateur u = optionnel()
                .orElseThrow(() -> new ErreurMetier(HttpStatus.UNAUTHORIZED, "Session expirée : reconnectez-vous."));
        if (!u.isActif()) {
            throw new ErreurMetier(HttpStatus.UNAUTHORIZED, "Ce compte est désactivé.");
        }
        return u;
    }

    public boolean aLeRole(Role role) {
        return optionnel().map(u -> u.getRole() == role).orElse(false);
    }

    /** Exécute une action comme si cet utilisateur était connecté (jeu de démo). */
    public <T> T enTantQue(Utilisateur u, Supplier<T> action) {
        Long avant = SUBSTITUTION.get();
        SUBSTITUTION.set(u.getId());
        try {
            return action.get();
        } finally {
            if (avant == null) SUBSTITUTION.remove(); else SUBSTITUTION.set(avant);
        }
    }
}
