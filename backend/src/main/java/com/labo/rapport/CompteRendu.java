package com.labo.rapport;

import com.labo.demande.Demande;
import com.labo.security.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Table « compte_rendu » : créé quand la demande est validée (T4).
 * Le PDF est produit à la demande par OpenPDF (il reflète donc toujours les
 * éventuelles corrections) ; chemin_pdf contient l'URL de téléchargement.
 */
@Entity
@Table(name = "compte_rendu")
@Getter
@Setter
@NoArgsConstructor
public class CompteRendu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id")
    private Demande demande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "signataire_id")
    private Utilisateur signataire;

    @Column(name = "date_generation")
    private LocalDateTime dateGeneration;

    @Column(name = "chemin_pdf")
    private String cheminPdf;
}
