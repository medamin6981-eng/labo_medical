package com.labo.security.dto;

import com.labo.security.Role;
import com.labo.security.Utilisateur;

/** JSON « Utilisateur » du front (sans mot de passe). */
public record UtilisateurDto(Long id, String nom, String prenom, String email, Role role, boolean actif) {

    public static UtilisateurDto de(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole(), u.isActif());
    }
}
