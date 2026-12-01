package com.labo.portail;

import com.labo.demande.dto.DemandeDto;
import com.labo.patient.dto.PatientDto;
import com.labo.rendezvous.dto.RendezVousDto;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M9 – Portail patient : réservé aux comptes PATIENT. */
@RestController
@RequestMapping("/api/portail")
@PreAuthorize(Droits.PATIENT)
@Tag(name = "M9 – Portail patient")
public class PortailController {

    private final PortailService service;

    public PortailController(PortailService service) {
        this.service = service;
    }

    @GetMapping("/moi")
    public PatientDto moi() {
        return service.monDossier();
    }

    @GetMapping("/resultats")
    public List<DemandeDto> resultats() {
        return service.mesResultats();
    }

    @GetMapping("/rendez-vous")
    public List<RendezVousDto> rendezVous() {
        return service.mesRendezVous();
    }

    /** Ouvre le compte rendu : passe la demande à REMISE (T5). */
    @GetMapping("/resultats/{id}")
    public DemandeDto ouvrir(@PathVariable Long id) {
        return service.ouvrir(id);
    }
}
