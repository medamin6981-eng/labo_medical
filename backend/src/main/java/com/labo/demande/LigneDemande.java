package com.labo.demande;

import com.labo.examen.Examen;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Table « ligne_demande » : un examen demandé et le prix appliqué ce jour-là. */
@Entity
@Table(name = "ligne_demande")
@Getter
@Setter
@NoArgsConstructor
public class LigneDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id")
    private Demande demande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "examen_id")
    private Examen examen;

    @Column(name = "prix_applique")
    private BigDecimal prixApplique;
}
