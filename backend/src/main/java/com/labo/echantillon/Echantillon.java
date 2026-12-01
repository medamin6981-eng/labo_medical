package com.labo.echantillon;

import com.labo.common.ErreurMetier;
import com.labo.demande.Demande;
import com.labo.security.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Table « echantillon ». L'identifiant est unique et non modifiable (RG3). */
@Entity
@Table(name = "echantillon")
@Getter
@Setter
@NoArgsConstructor
public class Echantillon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** RG3 : updatable = false → Hibernate n'écrit jamais cette colonne après l'insertion. */
    @Column(updatable = false)
    private String identifiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id")
    private Demande demande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "preleveur_id")
    private Utilisateur preleveur;

    @Column(name = "code_barres", updatable = false)
    private String codeBarres;

    @Column(name = "date_prelevement")
    private LocalDateTime datePrelevement;

    /** null tant que l'échantillon n'a pas été contrôlé. */
    private Boolean conforme;

    @Column(name = "motif_rejet")
    private String motifRejet;

    @Enumerated(EnumType.STRING)
    private StatutEchantillon statut;

    /** Echantillon.genererCodeBarres() : la valeur encodée en Code 128 est l'identifiant. */
    public void genererCodeBarres() {
        this.codeBarres = identifiant;
    }

    /** PRELEVE → RECEPTIONNE */
    public void receptionner() {
        if (statut != StatutEchantillon.PRELEVE) {
            throw ErreurMetier.conflit("Cet échantillon a déjà été réceptionné.");
        }
        statut = StatutEchantillon.RECEPTIONNE;
    }

    /** RECEPTIONNE → CONFORME */
    public void declarerConforme() {
        if (statut != StatutEchantillon.RECEPTIONNE) {
            throw ErreurMetier.conflit("L'échantillon doit d'abord être réceptionné.");
        }
        statut = StatutEchantillon.CONFORME;
        conforme = true;
    }

    /** RG10 : RECEPTIONNE (ou CONFORME en cours d'analyse) → REJETE, avec un motif obligatoire. */
    public void rejeter(String motif) {
        if (motif == null || motif.isBlank()) {
            throw ErreurMetier.regle("Le motif de rejet est obligatoire (RG10).");
        }
        if (statut == StatutEchantillon.PRELEVE) {
            throw ErreurMetier.conflit("L'échantillon doit d'abord être réceptionné.");
        }
        if (statut == StatutEchantillon.REJETE) {
            throw ErreurMetier.conflit("Cet échantillon est déjà rejeté.");
        }
        statut = StatutEchantillon.REJETE;
        conforme = false;
        motifRejet = motif.trim();
    }
}
