package com.labo.demande;

import com.labo.common.ErreurMetier;
import com.labo.patient.Patient;
import com.labo.rendezvous.RendezVous;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Table « demande ». */
@Entity
@Table(name = "demande")
@Getter
@Setter
@NoArgsConstructor
public class Demande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(updatable = false)
    private String numero;

    /** RG2 : une demande concerne un et un seul patient. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    /** Rendez-vous à l'origine de la demande (facultatif). */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rendez_vous_id")
    private RendezVous rendezVous;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "medecin_prescripteur")
    private String medecinPrescripteur;

    private boolean urgence;

    @Enumerated(EnumType.STRING)
    private StatutDemande statut;

    @Column(name = "montant_total")
    private BigDecimal montantTotal;

    @Column(name = "part_assurance")
    private BigDecimal partAssurance;

    @Column(name = "part_patient")
    private BigDecimal partPatient;

    /** RG2 : composition Demande ◆ LigneDemande (au moins une ligne). */
    @OneToMany(mappedBy = "demande", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<LigneDemande> lignes = new ArrayList<>();

    /** RG11 : applique le résultat de CalculParts. */
    public void appliquerParts(CalculParts.Parts parts) {
        this.partAssurance = parts.partAssurance();
        this.partPatient = parts.partPatient();
    }

    /**
     * RG4 – DemandeService.changerStatut() : refuse toute transition absente
     * du diagramme d'états (aucune étape sautée, pas de retour arrière sauf T6).
     */
    public void changerStatut(StatutDemande nouveau) {
        if (!statut.peutPasserA(nouveau)) {
            throw ErreurMetier.conflit("Transition interdite : " + statut + " → " + nouveau + " (RG4).");
        }
        this.statut = nouveau;
    }
}
