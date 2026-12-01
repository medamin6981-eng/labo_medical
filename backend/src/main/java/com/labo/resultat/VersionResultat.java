package com.labo.resultat;

import com.labo.security.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Table « version_resultat » : historique des corrections d'un résultat validé (RG6). */
@Entity
@Table(name = "version_resultat")
@Getter
@Setter
@NoArgsConstructor
public class VersionResultat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resultat_id")
    private Resultat resultat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @Column(name = "ancienne_valeur")
    private String ancienneValeur;

    @Column(name = "date_modif")
    private LocalDateTime dateModif;

    private String motif;
}
