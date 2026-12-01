package com.labo.echantillon;

import com.labo.common.ErreurMetier;
import com.labo.echantillon.dto.EchantillonDto;
import com.labo.echantillon.dto.PrelevementRequest;
import com.labo.echantillon.dto.RejetRequest;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M6 – Échantillons : prélèvement (préleveur), réception et contrôle (technicien). */
@RestController
@RequestMapping("/api")
@Tag(name = "M6 – Échantillons")
public class EchantillonController {

    private final EchantillonService service;
    private final EchantillonRepository repository;

    public EchantillonController(EchantillonService service, EchantillonRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @GetMapping("/echantillons")
    @PreAuthorize(Droits.PERSONNEL)
    public List<EchantillonDto> lister() {
        return service.lister();
    }

    @GetMapping("/demandes/{id}/echantillons")
    @PreAuthorize(Droits.PERSONNEL)
    public List<EchantillonDto> deLaDemande(@PathVariable Long id) {
        return service.deLaDemande(id);
    }

    @PostMapping("/echantillons")
    @PreAuthorize(Droits.PRELEVEUR)
    @ResponseStatus(HttpStatus.CREATED)
    public EchantillonDto prelever(@Valid @RequestBody PrelevementRequest req) {
        return service.prelever(req.demandeId());
    }

    @PatchMapping("/echantillons/{id}/reception")
    @PreAuthorize(Droits.TECHNICIEN)
    public EchantillonDto receptionner(@PathVariable Long id) {
        return service.receptionner(id);
    }

    @PatchMapping("/echantillons/{id}/conforme")
    @PreAuthorize(Droits.TECHNICIEN)
    public EchantillonDto declarerConforme(@PathVariable Long id) {
        return service.declarerConforme(id);
    }

    @PatchMapping("/echantillons/{id}/rejet")
    @PreAuthorize(Droits.TECHNICIEN)
    public EchantillonDto rejeter(@PathVariable Long id, @Valid @RequestBody RejetRequest req) {
        return service.rejeter(id, req.motif());
    }

    /** Image PNG du code-barres (Code 128) à imprimer sur l'étiquette du tube. */
    @GetMapping(value = "/echantillons/{id}/code-barres", produces = MediaType.IMAGE_PNG_VALUE)
    @PreAuthorize(Droits.PERSONNEL)
    public ResponseEntity<byte[]> codeBarres(@PathVariable Long id) {
        Echantillon e = repository.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Échantillon"));
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(CodeBarres.png(e.getCodeBarres()));
    }
}
