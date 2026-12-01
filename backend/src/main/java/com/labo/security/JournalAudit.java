package com.labo.security;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Table « journal_audit » : traçabilité des actions critiques. */
@Entity
@Table(name = "journal_audit")
@Getter
@Setter
@NoArgsConstructor
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** null = action du système (ex. jeu de démonstration). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    private String action;
    private String entite;

    @Column(name = "id_entite")
    private Long idEntite;

    @Column(name = "date_action")
    private LocalDateTime dateAction;

    private String details;
}
