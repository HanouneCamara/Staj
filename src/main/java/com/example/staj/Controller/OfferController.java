package com.example.staj.Controller;

import com.example.staj.DTO.OfferDTO;
import com.example.staj.Entities.Offer;
import com.example.staj.Entities.User;
import com.example.staj.Service.ServiceImpl.OfferImpl;
import com.example.staj.Service.ServiceImpl.UserImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class OfferController {

    private final OfferImpl offerImpl;

    public OfferController(OfferImpl offerImpl) {
        this.offerImpl = offerImpl;
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<OfferDTO> createOffer(@RequestBody Offer offer){
        return ResponseEntity.ok(offerImpl.publierOffre(offer));

    }

    @GetMapping("/myoffers")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<List<OfferDTO>> getMyOffers() {
        return ResponseEntity.ok(offerImpl.getMyOffres());
    }
    @GetMapping("/all-offers")
    public ResponseEntity<List<OfferDTO>> getAllOffers() {
        return ResponseEntity.ok(offerImpl.getAllOffers());
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<OfferDTO> updateOffer(@PathVariable Integer id, @RequestBody Offer offer) {
        return ResponseEntity.ok(offerImpl.modifierOffre(id, offer));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<String> deleteOffer(@PathVariable Integer id) {
        offerImpl.supprimerOffre(id);
        return ResponseEntity.ok("Offre supprimée avec succès");
    }
}
