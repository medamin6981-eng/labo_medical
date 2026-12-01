package com.labo.rendezvous;

import com.labo.common.ErreurMetier;
import com.labo.patient.Patient;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Table « rendez_vous ». */
@Entity
@Table(name = "rendez_vous")
@Getter
@Setter
@NoArgsConstructor
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creneau_id")
    private Creneau creneau;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @Column(name = "date_reservation")
    private LocalDateTime dateReservation;

    @Enumerated(EnumType.STRING)
    private StatutRdv statut;

    @Enumerated(EnumType.STRING)
    private LieuRdv lieu;

    @Column(name = "adresse_domicile")
    private String adresseDomicile;

    private String motif;

    /* ------------- Méthodes du diagramme de classes (page 6) ------------- */

    public void confirmer() {
        if (statut != StatutRdv.EN_ATTENTE && statut != StatutRdv.REPORTE) {
            throw ErreurMetier.conflit("Seul un rendez-vous en attente ou reporté peut être confirmé.");
        }
        statut = StatutRdv.CONFIRME;
    }

    public void annuler() {
        verifierModifiable();
        statut = StatutRdv.ANNULE;
    }

    public void reporter(Creneau nouveauCreneau) {
        verifierModifiable();
        creneau = nouveauCreneau;
        statut = StatutRdv.REPORTE;
    }

    /** Le patient est venu : une demande d'analyses a été créée depuis ce rendez-vous. */
    public void honorer() {
        if (statut == StatutRdv.ANNULE || statut == StatutRdv.HONORE) {
            throw ErreurMetier.conflit("Ce rendez-vous est déjà " + (statut == StatutRdv.ANNULE ? "annulé." : "honoré."));
        }
        statut = StatutRdv.HONORE;
    }

    private void verifierModifiable() {
        if (statut == StatutRdv.ANNULE || statut == StatutRdv.HONORE) {
            throw ErreurMetier.conflit("Ce rendez-vous est " + (statut == StatutRdv.ANNULE ? "annulé" : "honoré") + " : il ne peut plus être modifié.");
        }
    }
}
