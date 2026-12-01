package com.labo.examen;

import com.labo.common.ErreurMetier;
import com.labo.examen.dto.*;
import com.labo.security.JournalService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** M3 – Catalogue des examens. */
@Service
public class CatalogueService {

    private final ExamenRepository examens;
    private final FamilleExamenRepository familles;
    private final BilanRepository bilans;
    private final JournalService journal;

    public CatalogueService(ExamenRepository examens, FamilleExamenRepository familles,
                            BilanRepository bilans, JournalService journal) {
        this.examens = examens;
        this.familles = familles;
        this.bilans = bilans;
        this.journal = journal;
    }

    @Transactional(readOnly = true)
    public List<ExamenDto> examens() {
        return examens.toutAvecReferences().stream().map(ExamenDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<FamilleExamenDto> familles() {
        return familles.findAll(Sort.by("id")).stream().map(FamilleExamenDto::de).toList();
    }

    @Transactional(readOnly = true)
    public List<BilanDto> bilans() {
        return bilans.toutAvecExamens().stream().map(BilanDto::de).toList();
    }

    @Transactional
    public ExamenDto creer(ExamenRequest req) {
        String code = req.code().trim().toUpperCase();
        if (examens.existsByCodeIgnoreCase(code)) {
            throw ErreurMetier.conflit("Ce code examen existe déjà.");
        }
        Examen e = new Examen();
        e.setCode(code);
        e.setLibelle(req.libelle().trim());
        e.setPrix(req.prix());
        e.setDelaiHeures(req.delaiHeures());
        e.setTypeEchantillon(req.typeEchantillon());
        e.setUnite(req.unite() == null ? "" : req.unite().trim());
        e.setFamille(familles.findById(req.familleId()).orElseThrow(() -> ErreurMetier.introuvable("Famille d'examens")));
        e.setActif(true);
        if (req.valeursReference() != null) {
            for (ValeurReferenceDto v : req.valeursReference()) {
                if (v.ageMax() < v.ageMin() || v.valeurMax() < v.valeurMin()) {
                    throw ErreurMetier.regle("Valeur de référence incohérente : le maximum doit être supérieur au minimum.");
                }
                ValeurReference r = new ValeurReference();
                r.setExamen(e);
                r.setSexe(v.sexe());
                r.setAgeMin(v.ageMin());
                r.setAgeMax(v.ageMax());
                r.setValeurMin(v.valeurMin());
                r.setValeurMax(v.valeurMax());
                e.getValeursReference().add(r);
            }
        }
        examens.save(e);
        journal.tracer("CREATION_EXAMEN", "Examen", e.getId(), e.getCode() + " – " + e.getLibelle());
        return ExamenDto.de(e);
    }

    /** RG12 : désactivation / réactivation (un examen inactif ne peut plus être demandé). */
    @Transactional
    public ExamenDto basculerActif(Long id) {
        Examen e = examens.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Examen"));
        e.setActif(!e.isActif());
        journal.tracer(e.isActif() ? "REACTIVATION_EXAMEN" : "DESACTIVATION_EXAMEN", "Examen", id, e.getCode());
        return ExamenDto.de(e);
    }
}
