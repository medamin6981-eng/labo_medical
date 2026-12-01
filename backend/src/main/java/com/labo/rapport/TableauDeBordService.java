package com.labo.rapport;

import com.labo.demande.DemandeRepository;
import com.labo.demande.StatutDemande;
import com.labo.echantillon.EchantillonRepository;
import com.labo.echantillon.StatutEchantillon;
import com.labo.rapport.dto.StatistiquesJour;
import com.labo.resultat.ResultatRepository;
import com.labo.rendezvous.RendezVousRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Chiffres du jour affichés sur le tableau de bord. */
@Service
public class TableauDeBordService {

    private final DemandeRepository demandes;
    private final EchantillonRepository echantillons;
    private final ResultatRepository resultats;
    private final RendezVousRepository rendezVous;

    public TableauDeBordService(DemandeRepository demandes, EchantillonRepository echantillons,
                                ResultatRepository resultats, RendezVousRepository rendezVous) {
        this.demandes = demandes;
        this.echantillons = echantillons;
        this.resultats = resultats;
        this.rendezVous = rendezVous;
    }

    @Transactional(readOnly = true)
    public StatistiquesJour statistiques() {
        LocalDate aujourdhui = LocalDate.now();
        LocalDateTime debut = aujourdhui.atStartOfDay();
        LocalDateTime fin = debut.plusDays(1);
        return new StatistiquesJour(
                demandes.patientsEntre(debut, fin),
                demandes.countByStatutNotIn(List.of(StatutDemande.VALIDEE, StatutDemande.REMISE)),
                echantillons.countByStatutIn(List.of(StatutEchantillon.PRELEVE, StatutEchantillon.RECEPTIONNE)),
                resultats.countByValeurIsNotNullAndVerrouilleFalse(),
                rendezVous.duJour(aujourdhui),
                Optional.ofNullable(demandes.recetteEntre(debut, fin)).orElse(BigDecimal.ZERO));
    }
}
