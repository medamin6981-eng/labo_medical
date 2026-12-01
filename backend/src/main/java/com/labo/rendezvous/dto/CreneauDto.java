package com.labo.rendezvous.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.labo.rendezvous.Creneau;

import java.time.LocalDate;
import java.time.LocalTime;

/** JSON « Creneau » du front (heures au format "08:00"). */
public record CreneauDto(Long id, LocalDate date,
                         @JsonFormat(pattern = "HH:mm") LocalTime heureDebut,
                         @JsonFormat(pattern = "HH:mm") LocalTime heureFin,
                         Integer capacite, long nbReservations) {

    public static CreneauDto de(Creneau c, long nbReservations) {
        return new CreneauDto(c.getId(), c.getDate(), c.getHeureDebut(), c.getHeureFin(), c.getCapacite(), nbReservations);
    }
}
