package com.labo.patient.dto;

import com.labo.assurance.dto.AffiliationDto;
import com.labo.patient.Patient;
import com.labo.patient.Sexe;

import java.time.LocalDate;

/**
 * JSON « Patient » du front.
 * affiliation : affiliation EN COURS (null si aucune).
 * emailPortail : email du compte portail (null si le patient n'en a pas).
 */
public record PatientDto(Long id, String numeroDossier, String nom, String prenom, Sexe sexe,
                         LocalDate dateNaissance, String telephone, String adresse, boolean actif,
                         AffiliationDto affiliation, String emailPortail) {

    public static PatientDto de(Patient p, AffiliationDto affiliation) {
        return new PatientDto(p.getId(), p.getNumeroDossier(), p.getNom(), p.getPrenom(), p.getSexe(),
                p.getDateNaissance(), p.getTelephone(), p.getAdresse(), p.isActif(), affiliation,
                p.getCompte() == null ? null : p.getCompte().getEmail());
    }
}
