package com.labo.resultat;

import com.labo.resultat.dto.CorrectionRequest;
import com.labo.resultat.dto.ResultatDto;
import com.labo.resultat.dto.SaisieRequest;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M7 – Résultats : saisie (technicien), validation et correction (biologiste). */
@RestController
@RequestMapping("/api")
@Tag(name = "M7 – Résultats et validation")
public class ResultatController {

    private final ResultatService service;

    public ResultatController(ResultatService service) {
        this.service = service;
    }

    @GetMapping("/resultats")
    @PreAuthorize(Droits.PERSONNEL)
    public List<ResultatDto> lister() {
        return service.lister();
    }

    /** Le patient y accède pour SA demande validée (RG7, contrôlé dans le service). */
    @GetMapping("/demandes/{id}/resultats")
    @PreAuthorize(Droits.PERSONNEL_OU_PATIENT)
    public List<ResultatDto> deLaDemande(@PathVariable Long id) {
        return service.deLaDemande(id);
    }

    @PutMapping("/resultats/{id}")
    @PreAuthorize(Droits.TECHNICIEN)
    public ResultatDto saisir(@PathVariable Long id, @Valid @RequestBody SaisieRequest req) {
        return service.saisir(id, req.valeur());
    }

    @PostMapping("/resultats/{id}/validation")
    @PreAuthorize(Droits.BIOLOGISTE)
    public ResultatDto valider(@PathVariable Long id) {
        return service.valider(id);
    }

    @PostMapping("/resultats/{id}/corrections")
    @PreAuthorize(Droits.BIOLOGISTE)
    public ResultatDto corriger(@PathVariable Long id, @Valid @RequestBody CorrectionRequest req) {
        return service.corriger(id, req.valeur(), req.motif());
    }
}
