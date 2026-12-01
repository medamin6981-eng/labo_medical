package com.labo.rendezvous;

import com.labo.rendezvous.dto.*;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** M5 – Créneaux et rendez-vous. */
@RestController
@RequestMapping("/api")
@Tag(name = "M5 – Rendez-vous")
public class RendezVousController {

    private final RendezVousService service;

    public RendezVousController(RendezVousService service) {
        this.service = service;
    }

    /** GET /creneaux?debut=2026-12-01&fin=2026-12-07 (le patient en a besoin pour réserver). */
    @GetMapping("/creneaux")
    @PreAuthorize(Droits.PERSONNEL_OU_PATIENT)
    public List<CreneauDto> creneaux(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.creneaux(debut, fin);
    }

    @PostMapping("/creneaux/generation")
    @PreAuthorize(Droits.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public List<CreneauDto> generer(@Valid @RequestBody GenerationCreneauxRequest req) {
        return service.generer(req);
    }

    @GetMapping("/rendez-vous")
    @PreAuthorize(Droits.PERSONNEL)
    public List<RendezVousDto> lister() {
        return service.lister();
    }

    @PostMapping("/rendez-vous")
    @PreAuthorize(Droits.ACCUEIL_OU_PATIENT)
    @ResponseStatus(HttpStatus.CREATED)
    public RendezVousDto reserver(@Valid @RequestBody RendezVousRequest req) {
        return service.reserver(req);
    }

    @PatchMapping("/rendez-vous/{id}")
    @PreAuthorize(Droits.ACCUEIL)
    public RendezVousDto modifier(@PathVariable Long id, @Valid @RequestBody ActionRendezVousRequest req) {
        return service.modifier(id, req);
    }
}
