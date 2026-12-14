package com.example.projet_dev.controller;



import com.example.projet_dev.entity.DemandeDeSang;
import com.example.projet_dev.entity.Hopital;
import com.example.projet_dev.entity.Patient;
import com.example.projet_dev.service.DemandeDeSangService;
import com.example.projet_dev.service.HopitalService;
import com.example.projet_dev.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hopitaux")
@RequiredArgsConstructor
public class HopitalController {

    private final HopitalService service;
    private final PatientService patientService;
    private final DemandeDeSangService demandeService;

    @GetMapping
    public List<Hopital> getAll(@RequestParam(required = false) String ville) {
        return ville == null ? service.findAll() : service.findByVille(ville);
    }

    @GetMapping("/{id}")
    public Hopital getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Hopital create(@RequestBody Hopital hopital) {
        return service.create(hopital);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('HOPITAL') and #id == principal.id)")
    public Hopital update(@PathVariable Long id, @RequestBody Hopital hopital) {
        return service.update(id, hopital);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ----- relations -----

    /** Hopital gere Patient */
    @GetMapping("/{id}/patients")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('HOPITAL') and #id == principal.id)")
    public List<Patient> getPatients(@PathVariable Long id) {
        return patientService.findByHopital(id);
    }

    /** Hopital.suivreDemande() */
    @GetMapping("/{id}/demandes")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('HOPITAL') and #id == principal.id)")
    public List<DemandeDeSang> getDemandes(@PathVariable Long id) {
        return demandeService.findByHopital(id);
    }

    /** Hopital.envoyerDemande() */
    @PostMapping("/{id}/demandes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or (hasRole('HOPITAL') and #id == principal.id)")
    public DemandeDeSang envoyerDemande(@PathVariable Long id, @RequestBody DemandeDeSang demande) {
        return demandeService.envoyer(id, demande);
    }
}
