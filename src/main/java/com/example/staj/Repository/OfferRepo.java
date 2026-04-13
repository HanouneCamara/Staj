package com.example.staj.Repository;

import com.example.staj.Entities.Offer;
import com.example.staj.Entities.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OfferRepo extends JpaRepository<Offer, Integer> {
    //afficher les offres d'une entreprise
    List<Offer> findByCompany_IdUser(Integer idUser);

    List<Offer> findByStatus(OfferStatus status);
}
