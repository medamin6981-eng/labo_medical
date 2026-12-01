package com.labo.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Transforme toutes les exceptions en réponses { "message": "…" }
 * avec le bon code HTTP (contrat d'API du front, README).
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger log = LoggerFactory.getLogger(GestionnaireErreurs.class);

    @ExceptionHandler(ErreurMetier.class)
    public ResponseEntity<ReponseErreur> metier(ErreurMetier e) {
        return ResponseEntity.status(e.getStatut()).body(new ReponseErreur(e.getMessage()));
    }

    /** Erreurs de @Valid : on renvoie le premier message (ex. « Le nom est obligatoire. »). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ReponseErreur> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(f -> f.getDefaultMessage())
                .orElse("Données invalides.");
        return ResponseEntity.badRequest().body(new ReponseErreur(message));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ReponseErreur> illisible(Exception e) {
        return ResponseEntity.badRequest().body(new ReponseErreur("Requête mal formée."));
    }

    /** Levée par @PreAuthorize quand le rôle ne convient pas. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ReponseErreur> refus(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ReponseErreur("Accès refusé : votre rôle ne permet pas cette action."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ReponseErreur> integrite(DataIntegrityViolationException e) {
        log.warn("Contrainte de base de données violée : {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ReponseErreur("Opération refusée : elle contredit une contrainte des données."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ReponseErreur> routeInconnue(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ReponseErreur("Route inconnue."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ReponseErreur> inattendue(Exception e) {
        // Erreurs standard de Spring MVC (méthode non autorisée, paramètre manquant…) : on garde leur code
        if (e instanceof ErrorResponse er) {
            return ResponseEntity.status(er.getStatusCode()).body(new ReponseErreur(e.getMessage()));
        }
        log.error("Erreur inattendue", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ReponseErreur("Erreur interne du serveur."));
    }
}
