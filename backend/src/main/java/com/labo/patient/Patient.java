package com.labo.patient;

import com.labo.common.Dates;
import com.labo.security.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Table « patient ». numeroDossier est généré par le système (RG1). */
@Entity
@Table(name = "patient")
@Getter
@Setter
@NoArgsConstructor
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_dossier", updatable = false)
    private String numeroDossier;

    /** Compte du portail patient (facultatif). */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur compte;

    private String nom;
    private String prenom;

    @Enumerated(EnumType.STRING)
    private Sexe sexe;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    private String telephone;
    private String adresse;

    /** RG12 : désactivation logique, jamais de suppression. */
    private boolean actif = true;

    /** « NOM Prénom », format d'affichage des listes du front. */
    public String nomAffichage() {
        return nom + " " + prenom;
    }

    public int age(LocalDate aLaDate) {
        return Dates.age(dateNaissance, aLaDate);
    }
}
