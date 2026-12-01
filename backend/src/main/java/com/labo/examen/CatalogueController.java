package com.labo.examen;

import com.labo.examen.dto.BilanDto;
import com.labo.examen.dto.ExamenDto;
import com.labo.examen.dto.ExamenRequest;
import com.labo.examen.dto.FamilleExamenDto;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M3 – Catalogue : lecture pour le personnel, écriture pour l'administrateur. */
@RestController
@RequestMapping("/api")
@Tag(name = "M3 – Catalogue des examens")
public class CatalogueController {

    private final CatalogueService service;

    public CatalogueController(CatalogueService service) {
        this.service = service;
    }

    @GetMapping("/examens")
    @PreAuthorize(Droits.PERSONNEL)
    public List<ExamenDto> examens() {
        return service.examens();
    }

    @GetMapping("/familles-examens")
    @PreAuthorize(Droits.PERSONNEL)
    public List<FamilleExamenDto> familles() {
        return service.familles();
    }

    @GetMapping("/bilans")
    @PreAuthorize(Droits.PERSONNEL)
    public List<BilanDto> bilans() {
        return service.bilans();
    }

    @PostMapping("/examens")
    @PreAuthorize(Droits.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public ExamenDto creer(@Valid @RequestBody ExamenRequest req) {
        return service.creer(req);
    }

    @PatchMapping("/examens/{id}/actif")
    @PreAuthorize(Droits.ADMIN)
    public ExamenDto basculerActif(@PathVariable Long id) {
        return service.basculerActif(id);
    }
}
