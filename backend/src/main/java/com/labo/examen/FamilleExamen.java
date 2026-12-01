package com.labo.examen;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table « famille_examen » (Hématologie, Biochimie…). */
@Entity
@Table(name = "famille_examen")
@Getter
@Setter
@NoArgsConstructor
public class FamilleExamen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelle;
}
