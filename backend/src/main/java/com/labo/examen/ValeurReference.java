package com.labo.examen;

import com.labo.patient.Sexe;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table « valeur_reference » : bornes normales selon le sexe et l'âge (RG8). */
@Entity
@Table(name = "valeur_reference")
@Getter
@Setter
@NoArgsConstructor
public class ValeurReference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "examen_id")
    private Examen examen;

    @Enumerated(EnumType.STRING)
    private Sexe sexe;

    @Column(name = "age_min")
    private Integer ageMin;

    @Column(name = "age_max")
    private Integer ageMax;

    @Column(name = "valeur_min")
    private Double valeurMin;

    @Column(name = "valeur_max")
    private Double valeurMax;

    public boolean convientA(Sexe s, int age) {
        return sexe == s && age >= ageMin && age <= ageMax;
    }
}
