package com.labo.rendezvous.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.labo.rendezvous.LieuRdv;
import com.labo.rendezvous.RendezVous;
import com.labo.rendezvous.StatutRdv;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** JSON « RendezVous » du front. */
public record RendezVousDto(Long id, Long creneauId, LocalDate date,
                            @JsonFormat(pattern = "HH:mm") LocalTime heureDebut,
                            @JsonFormat(pattern = "HH:mm") LocalTime heureFin,
                            Long patientId, String patientNom, LocalDateTime dateReservation,
                            StatutRdv statut, LieuRdv lieu, String adresseDomicile, String motif) {

    public static RendezVousDto de(RendezVous r) {
        var c = r.getCreneau();
        var p = r.getPatient();
        return new RendezVousDto(r.getId(), c.getId(), c.getDate(), c.getHeureDebut(), c.getHeureFin(),
                p.getId(), p.nomAffichage(), r.getDateReservation(), r.getStatut(), r.getLieu(),
                r.getAdresseDomicile(), r.getMotif());
    }
}
