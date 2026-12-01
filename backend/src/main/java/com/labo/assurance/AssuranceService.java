package com.labo.assurance;

import com.labo.assurance.dto.AssuranceDto;
import com.labo.assurance.dto.AssuranceRequest;
import com.labo.assurance.dto.ConventionDto;
import com.labo.assurance.dto.ConventionRequest;
import com.labo.common.ErreurMetier;
import com.labo.security.JournalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;

/** M10 – Assurances et conventions. */
@Service
public class AssuranceService {

    private final AssuranceRepository assurances;
    private final ConventionRepository conventions;
    private final JournalService journal;

    public AssuranceService(AssuranceRepository assurances, ConventionRepository conventions, JournalService journal) {
        this.assurances = assurances;
        this.conventions = conventions;
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public List<AssuranceDto> lister() {
        return assurances.toutesAvecConventions().stream().map(AssuranceDto::de).toList();
    }

    @Transactional
    public AssuranceDto creer(AssuranceRequest req) {
        Assurance a = new Assurance();
        a.setNom(req.nom().trim());
        a.setContact(req.contact() == null ? null : req.contact().trim());
        assurances.save(a);
        journal.tracer("CREATION_ASSURANCE", "Assurance", a.getId(), a.getNom());
        return AssuranceDto.de(a);
    }

    @Transactional
    public ConventionDto creerConvention(ConventionRequest req) {
        Assurance a = assurances.findById(req.assuranceId()).orElseThrow(() -> ErreurMetier.introuvable("Assurance"));
        Convention c = new Convention();
        c.setAssurance(a);
        c.setLibelle(req.libelle().trim());
        c.setTauxCouverture(req.tauxCouverture().setScale(2, RoundingMode.HALF_UP));
        c.setPlafond(req.plafond());
        conventions.save(c);
        journal.tracer("CREATION_CONVENTION", "Convention", c.getId(),
                a.getNom() + " – " + c.getLibelle() + " (" + c.getTauxCouverture().movePointRight(2).stripTrailingZeros().toPlainString() + " %)");
        return ConventionDto.de(c);
    }
}
