package com.example.staj.Service.IService;

import com.example.staj.Entities.Offer;
import com.example.staj.Repository.OfferRepo;

import java.util.List;

public interface IOfferRecommendation {
    List<Offer> getRecommendedOffers();
}
