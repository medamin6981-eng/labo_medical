package com.labo.security;

import com.labo.common.ErreurMetier;
import com.labo.security.dto.LoginRequest;
import com.labo.security.dto.LoginResponse;
import com.labo.security.dto.UtilisateurDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** M1 – Connexion : vérifie email + mot de passe (BCrypt) et remet un jeton JWT. */
@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;
    private final JetonService jetons;
    private final JournalService journal;

    public AuthService(UtilisateurRepository utilisateurs, PasswordEncoder encodeur,
                       JetonService jetons, JournalService journal) {
        this.utilisateurs = utilisateurs;
        this.encodeur = encodeur;
        this.jetons = jetons;
        this.journal = journal;
    }

    @Transactional
    public LoginResponse connexion(LoginRequest req) {
        Utilisateur u = utilisateurs.findByEmailIgnoreCase(req.email().trim())
                .filter(x -> encodeur.matches(req.motDePasse(), x.getMotDePasseHash()))
                .orElseThrow(() -> new ErreurMetier(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect."));
        if (!u.isActif()) {
            throw new ErreurMetier(HttpStatus.UNAUTHORIZED, "Ce compte est désactivé.");
        }
        journal.tracerPar(u, "CONNEXION", "Utilisateur", u.getId(), "Ouverture de session");
        return new LoginResponse(jetons.generer(u), UtilisateurDto.de(u));
    }
}
