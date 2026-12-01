package com.labo.assurance;

import com.labo.patient.Patient;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Table « affiliation » : lien patient ↔ convention, sur une période. */
@Entity
@Table(name = "affiliation")
@Getter
@Setter
@NoArgsConstructor
public class Affiliation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "convention_id")
    private Convention convention;

    @Column(name = "numero_adherent")
    private String numeroAdherent;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    public boolean estEnCours(LocalDate jour) {
        return !jour.isBefore(dateDebut) && !jour.isAfter(dateFin);
    }
}
