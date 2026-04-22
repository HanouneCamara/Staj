package com.example.staj.Controller;

import com.example.staj.Entities.Offer;
import com.example.staj.Service.ServiceImpl.OfferRecommendationImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class OfferRecommendationController {

    private final OfferRecommendationImpl offerRecommendationimpl;

    public OfferRecommendationController(OfferRecommendationImpl offerRecommendationimpl) {
        this.offerRecommendationimpl = offerRecommendationimpl;
    }


    @GetMapping("/getMyRecommendations")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Offer>> getMyRecommendations() {
        return ResponseEntity.ok(offerRecommendationimpl.getRecommendedOffers());
    }
}