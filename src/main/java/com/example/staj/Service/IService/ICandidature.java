package com.example.staj.Service.IService;

import com.example.staj.DTO.CandidatureDTO;
import com.example.staj.Entities.Candidature;
import com.example.staj.Entities.StatutCandidature;

import java.util.List;

public interface ICandidature {
    CandidatureDTO postuler(Integer idOffer);
    CandidatureDTO convertToDTO(Candidature c);
    CandidatureDTO changerStatut(Integer candidatureId, StatutCandidature nouveauStatut);
    List<CandidatureDTO> getCandidaturesByOffer(Integer offerId);
    List<CandidatureDTO> getStudentApplications();
    List<CandidatureDTO> getAllReceivedForCompany();
}
