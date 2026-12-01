package com.labo.security.dto;

/** Réponse de POST /api/auth/login : le jeton JWT et l'utilisateur connecté. */
public record LoginResponse(String token, UtilisateurDto utilisateur) {
}
