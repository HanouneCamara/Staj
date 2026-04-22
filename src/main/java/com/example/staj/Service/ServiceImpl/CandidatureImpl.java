package com.example.staj.Service.ServiceImpl;

import com.example.staj.DTO.CandidatureDTO;
import com.example.staj.Entities.*;
import com.example.staj.Repository.CandidatureRepo;
import com.example.staj.Repository.OfferRepo;
import com.example.staj.Service.IService.ICandidature;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Transactional
@Service
public class CandidatureImpl implements ICandidature {
    private final CandidatureRepo candidatureRepo;
    private final OfferRepo offerRepo;
    private final UserImpl userImpl;

    public CandidatureImpl(CandidatureRepo candidatureRepo, OfferRepo offerRepo, UserImpl userImpl) {
        this.candidatureRepo = candidatureRepo;
        this.offerRepo = offerRepo;
        this.userImpl = userImpl;
    }

    @Override
    public CandidatureDTO postuler(Integer idOffer) {
        User currentUser = userImpl.getAuthenticatedUser();

        if (!(currentUser instanceof Student student)) {
            throw new RuntimeException("Seuls les étudiants peuvent postuler");
        }

        if (candidatureRepo.existsByStudent_IdUserAndOffer_Id(student.getIdUser(), idOffer)) {
            throw new RuntimeException("Vous avez déjà postulé à cette offre");
        }

        Offer offer = offerRepo.findById(idOffer)
                .orElseThrow(() -> new RuntimeException("Offre non trouvée"));

        Candidature candidature = new Candidature();
        candidature.setStudent(student);
        candidature.setOffer(offer);
        candidature.setDateCandidature(LocalDateTime.now());
        candidature.setStatut(StatutCandidature.EN_ATTENTE);
        return convertToDTO(candidatureRepo.save(candidature));
    }

    @Override
    public CandidatureDTO changerStatut(Integer candidatureId, StatutCandidature nouveauStatut) {
        Candidature candidature = candidatureRepo.findById(candidatureId)
                .orElseThrow(() -> new RuntimeException("Candidature non trouvée"));

        // l'entreprise connectée est  celle qui a publié l'offre
        User currentUser = userImpl.getAuthenticatedUser();
        if (!candidature.getOffer().getCompany().getIdUser().equals(currentUser.getIdUser())) {
            throw new RuntimeException("Vous n'avez pas le droit de modifier cette candidature");
        }

        candidature.setStatut(nouveauStatut);
        return convertToDTO(candidatureRepo.save(candidature));
    }

    @Override
    public List<CandidatureDTO> getCandidaturesByOffer(Integer offerId) {
        User currentUser = userImpl.getAuthenticatedUser();
        Offer offer = offerRepo.findById(offerId)
                .orElseThrow(() -> new RuntimeException("Offre non trouvée"));

        if (!offer.getCompany().getIdUser().equals(currentUser.getIdUser())) {
            throw new RuntimeException("Accès refusé : vous n'êtes pas l'auteur de cette offre");
        }

        return candidatureRepo.findByOffer_Id(offerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CandidatureDTO> getStudentApplications() {
        User currentUser = userImpl.getAuthenticatedUser();
        if (!(currentUser instanceof Student student)) {
            throw new RuntimeException("Action réservée aux étudiants");
        }

        return candidatureRepo.findByStudent_IdUser(student.getIdUser())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CandidatureDTO> getAllReceivedForCompany() {
        User currentUser = userImpl.getAuthenticatedUser();

        // Vérification de sécurité pour s'assurer que c'est bien une entreprise
        if (!(currentUser instanceof Company company)) {
            throw new RuntimeException("Action réservée aux entreprises");
        }

        // On passe company.getIdUser() en argument à la méthode du repository
        return candidatureRepo.findByOffer_Company_IdUserOrderByDateCandidatureDesc(company.getIdUser())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CandidatureDTO convertToDTO(Candidature c){
        CandidatureDTO dto = new CandidatureDTO();
        dto.setId(c.getId());
        dto.setDateCandidature(c.getDateCandidature());
        dto.setStatut(c.getStatut());

        if (c.getOffer() != null) {
            dto.setIdOffer(c.getOffer().getId());
            dto.setTitreOffre(c.getOffer().getTitre());
        }
        if (c.getStudent() != null) {
            dto.setIdUser(c.getStudent().getIdUser());
            dto.setNomCompletStudent(c.getStudent().getNom() + " " + c.getStudent().getPrenom());
            dto.setSpecialite(c.getStudent().getSpecialite());
            dto.setCvUrl(c.getStudent().getCvUrl());
        }
        return dto;
    }

}
