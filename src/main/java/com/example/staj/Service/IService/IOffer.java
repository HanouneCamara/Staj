package com.example.staj.Service.IService;

import com.example.staj.DTO.OfferDTO;
import com.example.staj.Entities.Offer;

import java.util.List;

public interface IOffer {
    OfferDTO publierOffre(Offer nouvelleOffre);
    OfferDTO convertToDTO(Offer offer);
    List<OfferDTO> getMyOffres();
    List<OfferDTO> getAllOffers();
    OfferDTO modifierOffre(Integer id, Offer offreModifiee);
    void supprimerOffre(Integer id);
    OfferDTO getOfferById(Integer id);
    void deleteOfferByAdmin(Integer id);
}
