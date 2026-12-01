package com.labo.assurance;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Table « convention » : taux de couverture et plafond utilisés par RG11. */
@Entity
@Table(name = "convention")
@Getter
@Setter
@NoArgsConstructor
public class Convention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assurance_id")
    private Assurance assurance;

    private String libelle;

    /** 0.80 = 80 %. */
    @Column(name = "taux_couverture")
    private BigDecimal tauxCouverture;

    private BigDecimal plafond;
}
