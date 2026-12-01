package com.labo.rapport;

import com.labo.common.ErreurMetier;
import com.labo.demande.Demande;
import com.labo.demande.DemandeService;
import com.labo.echantillon.Echantillon;
import com.labo.echantillon.EchantillonRepository;
import com.labo.echantillon.StatutEchantillon;
import com.labo.rapport.dto.CompteRenduDto;
import com.labo.resultat.ResultatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** M8 – Compte rendu : informations et PDF (contrôle RG7 pour le patient). */
@Service
public class CompteRenduService {

    /** Fichier prêt à être envoyé au navigateur. */
    public record Fichier(String nom, byte[] contenu) {}

    private final CompteRenduRepository comptesRendus;
    private final DemandeService demandes;
    private final ResultatRepository resultats;
    private final EchantillonRepository echantillons;
    private final GenerateurPdf generateur;

    public CompteRenduService(CompteRenduRepository comptesRendus, DemandeService demandes,
                              ResultatRepository resultats, EchantillonRepository echantillons,
                              GenerateurPdf generateur) {
        this.comptesRendus = comptesRendus;
        this.demandes = demandes;
        this.resultats = resultats;
        this.echantillons = echantillons;
        this.generateur = generateur;
    }

    @Transactional(readOnly = true)
    public CompteRenduDto infos(Long demandeId) {
        return CompteRenduDto.de(charger(demandeId));
    }

    /** Le PDF est fabriqué à chaque appel : il reflète toujours les corrections (RG6). */
    @Transactional(readOnly = true)
    public Fichier pdf(Long demandeId) {
        CompteRendu cr = charger(demandeId);
        Demande d = cr.getDemande();
        LocalDateTime prelevement = echantillons.deLaDemande(d.getId()).stream()
                .filter(e -> e.getStatut() == StatutEchantillon.CONFORME)
                .map(Echantillon::getDatePrelevement)
                .findFirst().orElse(null);
        byte[] contenu = generateur.generer(d, resultats.deLaDemande(d.getId()), cr, prelevement);
        return new Fichier("compte-rendu-" + d.getNumero() + ".pdf", contenu);
    }

    private CompteRendu charger(Long demandeId) {
        demandes.chargerAvecControle(demandeId); // 404 si la demande n'existe pas ou n'est pas visible (RG7)
        return comptesRendus.findByDemandeId(demandeId)
                .orElseThrow(() -> new ErreurMetier(HttpStatus.NOT_FOUND, "Pas encore de compte rendu : la demande n'est pas validée."));
    }
}
