package com.example.staj.Controller;

import com.example.staj.DTO.CandidatureDTO;
import com.example.staj.Entities.StatutCandidature;
import com.example.staj.Service.ServiceImpl.CandidatureImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {
    private final CandidatureImpl candidatureimpl;

    public CandidatureController(CandidatureImpl candidatureimpl) {
        this.candidatureimpl = candidatureimpl;
    }
    @PostMapping("/postuler/{idOffer}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CandidatureDTO> postuler(@PathVariable Integer idOffer) {
        return ResponseEntity.ok(candidatureimpl.postuler(idOffer));
    }

    @GetMapping("/mes-postulations")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<CandidatureDTO>> getMyApplications() {
        return ResponseEntity.ok(candidatureimpl.getStudentApplications());
    }
    //entreprise -> candidat
    @GetMapping("/offre/{idOffer}")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<List<CandidatureDTO>> getCandidatsByOffre(@PathVariable Integer idOffer) {
        return ResponseEntity.ok(candidatureimpl.getCandidaturesByOffer(idOffer));
    }

    //accepter ou refuser candidat
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<CandidatureDTO> updateStatut(
            @PathVariable Integer id,
            @RequestParam StatutCandidature nouveauStatut) {
        return ResponseEntity.ok(candidatureimpl.changerStatut(id, nouveauStatut));
    }

    @GetMapping("/all-received")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<List<CandidatureDTO>> getAllReceived() {
        return ResponseEntity.ok(candidatureimpl.getAllReceivedForCompany());
    }
}
