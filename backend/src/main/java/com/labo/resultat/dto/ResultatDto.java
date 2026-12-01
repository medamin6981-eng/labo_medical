package com.labo.resultat.dto;

import com.labo.examen.ValeurReference;
import com.labo.resultat.Indicateur;
import com.labo.resultat.Resultat;

import java.time.LocalDateTime;
import java.util.List;

/** JSON « Resultat » du front. valeurMin / valeurMax : bornes applicables au patient (RG8). */
public record ResultatDto(Long id, Long ligneDemandeId, Long demandeId, String demandeNumero, String patientNom,
                          String examenCode, String examenLibelle, String unite, Double valeurMin, Double valeurMax,
                          String valeur, Indicateur indicateur, boolean verrouille, String technicienNom,
                          String biologisteNom, LocalDateTime dateSaisie, LocalDateTime dateValidation,
                          List<VersionResultatDto> versions, String echantillonIdentifiant, boolean urgence) {

    public static ResultatDto de(Resultat r) {
        var l = r.getLigneDemande();
        var d = l.getDemande();
        var e = l.getExamen();
        ValeurReference ref = r.reference().orElse(null);
        return new ResultatDto(r.getId(), l.getId(), d.getId(), d.getNumero(), d.getPatient().nomAffichage(),
                e.getCode(), e.getLibelle(), e.getUnite(),
                ref == null ? null : ref.getValeurMin(), ref == null ? null : ref.getValeurMax(),
                r.getValeur(), r.getIndicateur(), r.isVerrouille(),
                r.getTechnicien() == null ? null : r.getTechnicien().nomComplet(),
                r.getBiologiste() == null ? null : r.getBiologiste().nomComplet(),
                r.getDateSaisie(), r.getDateValidation(),
                r.getVersions().stream().map(VersionResultatDto::de).toList(),
                r.getEchantillon().getIdentifiant(), d.isUrgence());
    }
}
