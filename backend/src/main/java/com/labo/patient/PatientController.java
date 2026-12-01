package com.labo.patient;

import com.labo.demande.DemandeService;
import com.labo.demande.dto.DemandeDto;
import com.labo.patient.dto.CompteRequest;
import com.labo.patient.dto.PatientDto;
import com.labo.patient.dto.PatientRequest;
import com.labo.rendezvous.RendezVousService;
import com.labo.rendezvous.dto.RendezVousDto;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M2 – Patients : consultation par le personnel, gestion par l'accueil. */
@RestController
@RequestMapping("/api/patients")
@Tag(name = "M2 – Patients")
public class PatientController {

    private final PatientService service;
    private final DemandeService demandes;
    private final RendezVousService rendezVous;

    public PatientController(PatientService service, DemandeService demandes, RendezVousService rendezVous) {
        this.service = service;
        this.demandes = demandes;
        this.rendezVous = rendezVous;
    }

    /** GET /patients?recherche=… (nom, prénom, n° de dossier ou téléphone) */
    @GetMapping
    @PreAuthorize(Droits.PERSONNEL)
    public List<PatientDto> lister(@RequestParam(required = false, defaultValue = "") String recherche) {
        return service.lister(recherche);
    }

    @GetMapping("/{id}")
    @PreAuthorize(Droits.PERSONNEL)
    public PatientDto obtenir(@PathVariable Long id) {
        return service.obtenir(id);
    }

    @PostMapping
    @PreAuthorize(Droits.ACCUEIL)
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto creer(@Valid @RequestBody PatientRequest req) {
        return service.creer(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Droits.ACCUEIL)
    public PatientDto modifier(@PathVariable Long id, @Valid @RequestBody PatientRequest req) {
        return service.modifier(id, req);
    }

    /** RG12 : désactivation logique. */
    @PatchMapping("/{id}/actif")
    @PreAuthorize(Droits.ACCUEIL)
    public PatientDto basculerActif(@PathVariable Long id) {
        return service.basculerActif(id);
    }

    /** M9 : ouvre le compte du portail patient. */
    @PostMapping("/{id}/compte")
    @PreAuthorize(Droits.ACCUEIL)
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto creerCompte(@PathVariable Long id, @Valid @RequestBody CompteRequest req) {
        return service.creerCompte(id, req);
    }

    @GetMapping("/{id}/demandes")
    @PreAuthorize(Droits.PERSONNEL)
    public List<DemandeDto> demandes(@PathVariable Long id) {
        service.charger(id);
        return demandes.duPatient(id);
    }

    @GetMapping("/{id}/rendez-vous")
    @PreAuthorize(Droits.PERSONNEL)
    public List<RendezVousDto> rendezVous(@PathVariable Long id) {
        service.charger(id);
        return rendezVous.duPatient(id);
    }
}
