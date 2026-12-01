package com.labo.resultat;

import com.labo.common.Dates;
import com.labo.common.ErreurMetier;
import com.labo.demande.LigneDemande;
import com.labo.echantillon.Echantillon;
import com.labo.examen.ValeurReference;
import com.labo.security.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Table « resultat » : un résultat par examen demandé (ligne de demande). */
@Entity
@Table(name = "resultat")
@Getter
@Setter
@NoArgsConstructor
public class Resultat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ligne_demande_id")
    private LigneDemande ligneDemande;

    /** Tube sur lequel l'analyse est faite (traçabilité). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "echantillon_id")
    private Echantillon echantillon;

    /** RG5 : saisi par un technicien… */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technicien_id")
    private Utilisateur technicien;

    /** …validé par un biologiste. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biologiste_id")
    private Utilisateur biologiste;

    private String valeur;

    @Enumerated(EnumType.STRING)
    private Indicateur indicateur;

    /** RG6 : true après validation ; le résultat n'est plus modifiable que par correction. */
    private boolean verrouille;

    @Column(name = "date_saisie")
    private LocalDateTime dateSaisie;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @OneToMany(mappedBy = "resultat", cascade = CascadeType.ALL)
    @OrderBy("dateModif desc, id desc")
    private List<VersionResultat> versions = new ArrayList<>();

    /* ------------- Méthodes du diagramme de classes (page 5) ------------- */

    /** RG8 : bornes applicables au patient de la demande (sexe + âge le jour de la demande). */
    public Optional<ValeurReference> reference() {
        var demande = ligneDemande.getDemande();
        var patient = demande.getPatient();
        int age = patient.age(demande.getDateCreation().toLocalDate());
        return ligneDemande.getExamen().referencePour(patient.getSexe(), age);
    }

    /** RG8 – calculerIndicateur() */
    public Indicateur calculerIndicateur() {
        return reference().map(r -> Indicateur.calculer(valeur, r.getValeurMin(), r.getValeurMax())).orElse(null);
    }

    /** Saisie (ou modification avant validation) par le technicien. */
    public void saisir(String nouvelleValeur, Utilisateur technicien) {
        if (verrouille) {
            throw ErreurMetier.conflit("Résultat validé : il ne peut plus être modifié que par une correction (RG6).");
        }
        this.valeur = nouvelleValeur;
        this.indicateur = calculerIndicateur();
        this.technicien = technicien;
        this.dateSaisie = Dates.maintenant();
    }

    /** RG5 + RG6 – valider() : verrouille le résultat. */
    public void valider(Utilisateur biologiste) {
        if (verrouille) {
            throw ErreurMetier.conflit("Ce résultat est déjà validé.");
        }
        if (valeur == null) {
            throw ErreurMetier.regle("Impossible de valider un résultat non saisi.");
        }
        if (technicien != null && technicien.getId().equals(biologiste.getId())) {
            throw ErreurMetier.interdit("La saisie et la validation doivent être faites par deux personnes différentes (RG5).");
        }
        this.verrouille = true;
        this.biologiste = biologiste;
        this.dateValidation = Dates.maintenant();
    }

    /** RG6 – corriger(motif) : l'ancienne valeur est conservée dans une VersionResultat. */
    public VersionResultat corriger(String nouvelleValeur, String motif, Utilisateur auteur) {
        if (!verrouille) {
            throw ErreurMetier.regle("Ce résultat n'est pas encore validé : modifiez-le directement.");
        }
        if (motif == null || motif.isBlank()) {
            throw ErreurMetier.regle("Le motif de correction est obligatoire (RG6).");
        }
        if (nouvelleValeur.equals(valeur)) {
            throw ErreurMetier.regle("La nouvelle valeur est identique à l'ancienne.");
        }
        VersionResultat v = new VersionResultat();
        v.setResultat(this);
        v.setAuteur(auteur);
        v.setAncienneValeur(valeur);
        v.setDateModif(Dates.maintenant());
        v.setMotif(motif.trim());
        versions.add(0, v);
        this.valeur = nouvelleValeur;
        this.indicateur = calculerIndicateur();
        return v;
    }

    /** Après un nouveau prélèvement (RG10) : la mesure faite sur l'ancien tube n'a plus de valeur. */
    public void reprendreSur(Echantillon nouveau) {
        if (verrouille) return;
        this.echantillon = nouveau;
        this.valeur = null;
        this.indicateur = null;
        this.technicien = null;
        this.dateSaisie = null;
    }
}
