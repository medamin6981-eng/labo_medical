package com.labo.examen;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

/** Table « bilan » + table associative « bilan_examen ». */
@Entity
@Table(name = "bilan")
@Getter
@Setter
@NoArgsConstructor
public class Bilan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelle;
    private BigDecimal prix;

    @ManyToMany
    @JoinTable(name = "bilan_examen",
            joinColumns = @JoinColumn(name = "bilan_id"),
            inverseJoinColumns = @JoinColumn(name = "examen_id"))
    private Set<Examen> examens = new LinkedHashSet<>();
}
