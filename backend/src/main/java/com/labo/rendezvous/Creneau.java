package com.labo.rendezvous;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/** Table « creneau » : une plage horaire de capacité limitée (RG9). */
@Entity
@Table(name = "creneau")
@Getter
@Setter
@NoArgsConstructor
public class Creneau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    @Column(name = "heure_debut")
    private LocalTime heureDebut;

    @Column(name = "heure_fin")
    private LocalTime heureFin;

    private Integer capacite;

    /** RG9 – Creneau.estComplet() : nbReservations = rendez-vous non annulés. */
    public boolean estComplet(long nbReservations) {
        return nbReservations >= capacite;
    }
}
