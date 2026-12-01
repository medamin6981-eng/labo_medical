package com.labo.security;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table « utilisateur ». Le hash du mot de passe n'est jamais renvoyé au front. */
@Entity
@Table(name = "utilisateur")
@Getter
@Setter
@NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String email;

    @Column(name = "mot_de_passe_hash")
    private String motDePasseHash;

    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean actif = true;

    /** « Prénom NOM », utilisé pour l'affichage et la traçabilité. */
    public String nomComplet() {
        return prenom + " " + nom;
    }
}
