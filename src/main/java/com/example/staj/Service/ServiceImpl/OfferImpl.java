package com.example.staj.Service.ServiceImpl;

import com.example.staj.DTO.OfferDTO;
import com.example.staj.Entities.Company;
import com.example.staj.Entities.Offer;
import com.example.staj.Entities.OfferStatus;
import com.example.staj.Entities.User;
import com.example.staj.Repository.CompanyRepo;
import com.example.staj.Repository.OfferRepo;
import com.example.staj.Service.IService.IOffer;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Transactional
@Service
public class OfferImpl implements IOffer {
    private final OfferRepo offerRepo;
    private final UserImpl userImpl;

    public OfferImpl(OfferRepo offerRepo, UserImpl userImpl) {
        this.offerRepo = offerRepo;
        this.userImpl = userImpl;
    }

    @Override
    public OfferDTO publierOffre(Offer nouvelleOffre) {
        //recup user connecte
        User currentUser = userImpl.getAuthenticatedUser();
        // vérifie que c'est bien une entreprise
        if (!(currentUser instanceof Company company)) {
            throw new RuntimeException("Seule une entreprise peut publier une offre");
        }
        if (!company.isVerified()) {
            throw new RuntimeException("Votre compte entreprise est en attente de validation. " +
                    "Vous ne pourrez publier des offres qu'après approbation par l'administrateur.");
        }
        nouvelleOffre.setCompany(company);
        nouvelleOffre.setDatePublication(LocalDateTime.now());
        nouvelleOffre.setStatus(OfferStatus.OUVERTE);

        Offer savedOffer = offerRepo.save(nouvelleOffre);

        return convertToDTO(savedOffer);
    }

    @Override
    public List<OfferDTO> getMyOffres() {
        User currentUser = userImpl.getAuthenticatedUser();
        if (!(currentUser instanceof Company company)) {
            throw new RuntimeException("Accès réservé aux entreprises");
        }

        return offerRepo.findByCompany_IdUser(company.getIdUser())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<OfferDTO> getAllOffers() {
        return offerRepo.findByStatus(OfferStatus.OUVERTE)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public OfferDTO modifierOffre(Integer id, Offer offreModifiee) {
        Offer existingOffer = offerRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Offre non trouvée"));
        User currentUser = userImpl.getAuthenticatedUser();
        if (!existingOffer.getCompany().getIdUser().equals(currentUser.getIdUser())) {
            throw new RuntimeException("Vous n'avez pas le droit de modifier cette offre");
        }
        existingOffer.setTitre(offreModifiee.getTitre());
        existingOffer.setDescription(offreModifiee.getDescription());
        existingOffer.setDomaine(offreModifiee.getDomaine());
        existingOffer.setVille(offreModifiee.getVille());
        existingOffer.setRemuneration(offreModifiee.getRemuneration());
        existingOffer.setDureeMois(offreModifiee.getDureeMois());
        existingOffer.setDateDebut(offreModifiee.getDateDebut());
        existingOffer.setStatus(offreModifiee.getStatus());
        return convertToDTO(offerRepo.save(existingOffer));
    }

    @Override
    public void supprimerOffre(Integer id) {
        Offer offer = offerRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Offre non trouvée"));

        User currentUser = userImpl.getAuthenticatedUser();
        if (!offer.getCompany().getIdUser().equals(currentUser.getIdUser())) {
            throw new RuntimeException("Vous n'avez pas le droit de supprimer cette offre");
        }

        offerRepo.delete(offer);
    }

    @Override
    public OfferDTO getOfferById(Integer id) {
        Offer offer = offerRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Offre non trouvée avec l'id : " + id));
        return convertToDTO(offer);
    }

    public void deleteOfferByAdmin(Integer id) {
        if (!offerRepo.existsById(id)) {
            throw new RuntimeException("Offre non trouvée");
        }
        offerRepo.deleteById(id);
    }

    public OfferDTO convertToDTO(Offer offer) {
        OfferDTO dto = new OfferDTO();
        dto.setId(offer.getId());
        dto.setTitre(offer.getTitre());
        dto.setDescription(offer.getDescription());
        dto.setDomaine(offer.getDomaine());
        dto.setVille(offer.getVille());
        dto.setRemuneration(offer.getRemuneration());
        dto.setDureeMois(offer.getDureeMois());
        dto.setDateDebut(offer.getDateDebut());
        dto.setDatePublication(offer.getDatePublication());
        dto.setStatus(offer.getStatus());

        if (offer.getCompany() != null) {
            dto.setIdUser(offer.getCompany().getIdUser()); // Utilisation de idUser (héritage)
            dto.setNomEntreprise(offer.getCompany().getNomEntreprise());
        }
        return dto;
    }
}
