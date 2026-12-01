package com.labo.security;

import com.labo.common.ErreurMetier;
import com.labo.security.dto.JournalAuditDto;
import com.labo.security.dto.UtilisateurDto;
import com.labo.security.dto.UtilisateurRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** M1 – Gestion des comptes du personnel et consultation du journal. */
@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;
    private final JournalService journal;
    private final UtilisateurCourant courant;

    public UtilisateurService(UtilisateurRepository utilisateurs, PasswordEncoder encodeur,
                              JournalService journal, UtilisateurCourant courant) {
        this.utilisateurs = utilisateurs;
        this.encodeur = encodeur;
        this.journal = journal;
        this.courant = courant;
    }

    @Transactional(readOnly = true)
    public List<UtilisateurDto> lister() {
        return utilisateurs.findAll(Sort.by("id")).stream().map(UtilisateurDto::de).toList();
    }

    @Transactional
    public UtilisateurDto creer(UtilisateurRequest req) {
        if (req.role() == Role.PATIENT) {
            throw ErreurMetier.regle("Un compte patient se crée depuis la fiche du patient (bouton « Compte portail »).");
        }
        String email = req.email().trim().toLowerCase();
        if (utilisateurs.existsByEmailIgnoreCase(email)) {
            throw ErreurMetier.conflit("Cet email est déjà utilisé.");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(req.nom().trim().toUpperCase());
        u.setPrenom(req.prenom().trim());
        u.setEmail(email);
        u.setRole(req.role());
        u.setMotDePasseHash(encodeur.encode(req.motDePasse()));
        u.setActif(true);
        utilisateurs.save(u);
        journal.tracer("CREATION_COMPTE", "Utilisateur", u.getId(), email + " (" + u.getRole() + ")");
        return UtilisateurDto.de(u);
    }

    /** RG12 : on désactive / réactive un compte, on ne le supprime jamais. */
    @Transactional
    public UtilisateurDto basculerActif(Long id) {
        Utilisateur u = utilisateurs.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Utilisateur"));
        if (courant.id().map(id::equals).orElse(false)) {
            throw ErreurMetier.regle("Vous ne pouvez pas désactiver votre propre compte.");
        }
        u.setActif(!u.isActif());
        journal.tracer(u.isActif() ? "REACTIVATION_COMPTE" : "DESACTIVATION_COMPTE", "Utilisateur", id, u.getEmail());
        return UtilisateurDto.de(u);
    }

    public List<JournalAuditDto> journal() {
        return journal.dernieres(300);
    }
}
