package com.labo.rapport;

import com.labo.rapport.dto.CompteRenduDto;
import com.labo.rapport.dto.StatistiquesJour;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** M8 – Compte rendu PDF, et chiffres du tableau de bord. */
@RestController
@RequestMapping("/api")
@Tag(name = "M8 – Compte rendu et tableau de bord")
public class RapportController {

    private final CompteRenduService comptesRendus;
    private final TableauDeBordService tableauDeBord;

    public RapportController(CompteRenduService comptesRendus, TableauDeBordService tableauDeBord) {
        this.comptesRendus = comptesRendus;
        this.tableauDeBord = tableauDeBord;
    }

    @GetMapping("/demandes/{id}/compte-rendu")
    @PreAuthorize(Droits.PERSONNEL_OU_PATIENT)
    public CompteRenduDto compteRendu(@PathVariable Long id) {
        return comptesRendus.infos(id);
    }

    /** Le PDF officiel (OpenPDF), affiché dans le navigateur. */
    @GetMapping(value = "/demandes/{id}/rapport", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize(Droits.PERSONNEL_OU_PATIENT)
    public ResponseEntity<byte[]> rapport(@PathVariable Long id) {
        CompteRenduService.Fichier f = comptesRendus.pdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(f.nom()).build().toString())
                .body(f.contenu());
    }

    @GetMapping("/tableau-de-bord")
    @PreAuthorize(Droits.PERSONNEL)
    public StatistiquesJour statistiques() {
        return tableauDeBord.statistiques();
    }
}
