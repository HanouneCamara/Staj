package com.example.staj.Service.ServiceImpl;

import com.example.staj.Entities.Offer;
import com.example.staj.Entities.OfferStatus;
import com.example.staj.Entities.Student;
import com.example.staj.Entities.User;
import com.example.staj.Repository.OfferRepo;
import com.example.staj.Service.IService.IOfferRecommendation;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OfferRecommendationImpl implements IOfferRecommendation {
    private final OfferRepo offerRepo;
    private final UserImpl userImpl;

    public OfferRecommendationImpl(OfferRepo offerRepo, UserImpl userImpl) {
        this.offerRepo = offerRepo;
        this.userImpl = userImpl;
    }

    private static final Map<String, List<String>> KEYWORDS_DICT = new HashMap<>();
    static {
        KEYWORDS_DICT.put("génie logiciel", Arrays.asList("java", "spring", "angular", "react", "fullstack", "backend", "frontend", "api", "rest", "javascript", "typescript", "microservices"));
        KEYWORDS_DICT.put("systèmes et réseaux", Arrays.asList("linux", "docker", "kubernetes", "sécurité", "cloud", "aws", "azure", "administration", "réseau", "cisco", "firewall"));
        KEYWORDS_DICT.put("qata science", Arrays.asList("python", "machine learning", "ia", "intelligence artificielle", "data", "analyse", "sql", "pandas", "tensorflow", "big data"));
        KEYWORDS_DICT.put("sécurité informatique", Arrays.asList("cybersécurité", "pentest", "hacking", "audit", "cryptographie", "soc", "siem", "sécurité"));
        KEYWORDS_DICT.put("finance et comptabilité", Arrays.asList("audit", "comptabilité", "gestion", "banque", "fiscalité", "excel", "analyse financière", "bilan"));
    }

    @Override
    public List<Offer> getRecommendedOffers() {
        User currentUser = userImpl.getAuthenticatedUser();

        if (!(currentUser instanceof Student student)) {
            return new ArrayList<>();
        }

        // On récupère et on score
        return offerRepo.findAll().stream()
                .filter(o -> o.getStatus() == OfferStatus.OUVERTE)
                .map(offer -> {
                    int scoreMetier = calculateJobScore(offer, student); // Score métier uniquement
                    int scoreVille = calculateLocationScore(offer, student); // Score ville

                    // BARRIÈRE : Si le score métier est 0, on ignore l'offre (même si c'est la même ville)
                    if (scoreMetier == 0) return new AbstractMap.SimpleEntry<>(offer, -1);

                    return new AbstractMap.SimpleEntry<>(offer, scoreMetier + scoreVille);
                })
                .filter(entry -> entry.getValue() > 0) // Élimine les -1
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .limit(12)//top 12
                .collect(Collectors.toList());
    }

    private int calculateJobScore(Offer offer, Student student) {
        int score = 0;
        String specialite = student.getSpecialite().toLowerCase();
        String domaine = (offer.getDomaine() != null) ? offer.getDomaine().toLowerCase() : "";
        String desc = (offer.getDescription() != null) ? offer.getDescription().toLowerCase() : "";

        // 1. Match Domaine/Spécialité
        String[] specWords = specialite.split("[ /&]+");
        for (String word : specWords) {
            if (word.length() > 3 && domaine.contains(word)) { // word.length > 3 pour éviter les "et", "de"
                score += 50;
                break;
            }
        }

        // 2. Match Mots-clés
        List<String> keywords = KEYWORDS_DICT.getOrDefault(student.getSpecialite().trim().toLowerCase(), new ArrayList<>());
        for (String k : keywords) {
            if (desc.contains(k.toLowerCase())) score += 15;
        }
        return score;
    }

    private int calculateLocationScore(Offer offer, Student student) {
        if (offer.getVille() != null && student.getVille() != null &&
                offer.getVille().equalsIgnoreCase(student.getVille())) {
            return 25;
        }
        return 0;
    }
}