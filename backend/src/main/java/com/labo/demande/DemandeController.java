package com.labo.demande;

import com.labo.demande.dto.DemandeDto;
import com.labo.demande.dto.DemandeRequest;
import com.labo.demande.dto.StatutRequest;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M4 – Demandes d'analyses. */
@RestController
@RequestMapping("/api/demandes")
@Tag(name = "M4 – Demandes d'analyses")
public class DemandeController {

    private final DemandeService service;

    public DemandeController(DemandeService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize(Droits.PERSONNEL)
    public List<DemandeDto> lister() {
        return service.lister();
    }

    /** Le patient y accède aussi pour SA demande validée (contrôle RG7 dans le service). */
    @GetMapping("/{id}")
    @PreAuthorize(Droits.PERSONNEL_OU_PATIENT)
    public DemandeDto obtenir(@PathVariable Long id) {
        return service.obtenir(id);
    }

    @PostMapping
    @PreAuthorize(Droits.ACCUEIL)
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeDto creer(@Valid @RequestBody DemandeRequest req) {
        return service.creer(req);
    }

    /** Changement manuel, contrôlé par RG4 (les changements normaux sont automatiques). */
    @PatchMapping("/{id}/statut")
    @PreAuthorize(Droits.ADMIN)
    public DemandeDto changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest req) {
        return service.changerStatut(id, req.statut());
    }
}
