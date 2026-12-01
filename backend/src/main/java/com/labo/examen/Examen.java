package com.labo.examen;

import com.labo.patient.Sexe;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Table « examen ». */
@Entity
@Table(name = "examen")
@Getter
@Setter
@NoArgsConstructor
public class Examen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(updatable = false)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "famille_id")
    private FamilleExamen famille;

    private String libelle;
    private BigDecimal prix;

    @Column(name = "delai_heures")
    private Integer delaiHeures;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_echantillon")
    private TypeEchantillon typeEchantillon;

    private String unite;

    /** RG12 : un examen n'est jamais supprimé, il est désactivé. */
    private boolean actif = true;

    @OneToMany(mappedBy = "examen", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sexe, ageMin")
    private List<ValeurReference> valeursReference = new ArrayList<>();

    /**
     * RG8 : valeur de référence applicable à un patient (sexe + tranche d'âge).
     * À défaut de tranche exacte, on prend la plus proche pour le même sexe.
     */
    public Optional<ValeurReference> referencePour(Sexe sexe, int age) {
        return valeursReference.stream().filter(v -> v.convientA(sexe, age)).findFirst()
                .or(() -> valeursReference.stream()
                        .filter(v -> v.getSexe() == sexe)
                        .min(Comparator.comparingInt(v -> Math.min(Math.abs(age - v.getAgeMin()), Math.abs(age - v.getAgeMax())))));
    }
}
