package com.example.staj.Repository;

import com.example.staj.Entities.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidatureRepo extends JpaRepository<Candidature, Integer> {
    // Pour l'étudiant : voir ses propres postulations
    List<Candidature> findByStudent_IdUser(Integer studentId);

    // Pour l'entreprise : voir les candidats pour une offre spécifique
    List<Candidature> findByOffer_Id(Integer offerId);

    List<Candidature> findByOffer_Company_IdUserOrderByDateCandidatureDesc(Integer companyId);

    // Pour éviter de postuler deux fois à la même offre
    boolean existsByStudent_IdUserAndOffer_Id(Integer studentId, Integer offerId);
}
