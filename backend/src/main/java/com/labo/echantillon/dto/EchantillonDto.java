package com.labo.echantillon.dto;

import com.labo.echantillon.Echantillon;
import com.labo.echantillon.StatutEchantillon;
import com.labo.examen.TypeEchantillon;

import java.time.LocalDateTime;

/**
 * JSON « Echantillon » du front.
 * typeEchantillon : type du premier examen de la demande (un échantillon par demande).
 */
public record EchantillonDto(Long id, String identifiant, String codeBarres, Long demandeId, String demandeNumero,
                             String patientNom, TypeEchantillon typeEchantillon, LocalDateTime datePrelevement,
                             String preleveurNom, Boolean conforme, String motifRejet, StatutEchantillon statut,
                             boolean urgence) {

    public static EchantillonDto de(Echantillon e) {
        var d = e.getDemande();
        TypeEchantillon type = d.getLignes().isEmpty() ? TypeEchantillon.AUTRE
                : d.getLignes().get(0).getExamen().getTypeEchantillon();
        return new EchantillonDto(e.getId(), e.getIdentifiant(), e.getCodeBarres(), d.getId(), d.getNumero(),
                d.getPatient().nomAffichage(), type, e.getDatePrelevement(), e.getPreleveur().nomComplet(),
                e.getConforme(), e.getMotifRejet(), e.getStatut(), d.isUrgence());
    }
}
