package com.labo.assurance;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Table « assurance ». */
@Entity
@Table(name = "assurance")
@Getter
@Setter
@NoArgsConstructor
public class Assurance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String contact;

    @OneToMany(mappedBy = "assurance")
    @OrderBy("id")
    private List<Convention> conventions = new ArrayList<>();
}
