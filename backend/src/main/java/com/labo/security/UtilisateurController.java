package com.labo.security;

import com.labo.security.dto.JournalAuditDto;
import com.labo.security.dto.UtilisateurDto;
import com.labo.security.dto.UtilisateurRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M1 – Comptes et journal d'audit : réservé à l'administrateur. */
@RestController
@RequestMapping("/api")
@PreAuthorize(Droits.ADMIN)
@Tag(name = "M1 – Utilisateurs et journal d'audit")
public class UtilisateurController {

    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    @GetMapping("/utilisateurs")
    public List<UtilisateurDto> lister() {
        return service.lister();
    }

    @PostMapping("/utilisateurs")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDto creer(@Valid @RequestBody UtilisateurRequest req) {
        return service.creer(req);
    }

    @PatchMapping("/utilisateurs/{id}/actif")
    public UtilisateurDto basculerActif(@PathVariable Long id) {
        return service.basculerActif(id);
    }

    @GetMapping("/journal-audit")
    public List<JournalAuditDto> journal() {
        return service.journal();
    }
}
