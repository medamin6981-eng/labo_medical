package com.labo.assurance;

import com.labo.assurance.dto.AssuranceDto;
import com.labo.assurance.dto.AssuranceRequest;
import com.labo.assurance.dto.ConventionDto;
import com.labo.assurance.dto.ConventionRequest;
import com.labo.security.Droits;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** M10 – Assurances : consultation par le personnel, création par l'administrateur. */
@RestController
@RequestMapping("/api")
@Tag(name = "M10 – Assurances et conventions")
public class AssuranceController {

    private final AssuranceService service;

    public AssuranceController(AssuranceService service) {
        this.service = service;
    }

    @GetMapping("/assurances")
    @PreAuthorize(Droits.PERSONNEL)
    public List<AssuranceDto> lister() {
        return service.lister();
    }

    @PostMapping("/assurances")
    @PreAuthorize(Droits.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public AssuranceDto creer(@Valid @RequestBody AssuranceRequest req) {
        return service.creer(req);
    }

    @PostMapping("/conventions")
    @PreAuthorize(Droits.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public ConventionDto creerConvention(@Valid @RequestBody ConventionRequest req) {
        return service.creerConvention(req);
    }
}
