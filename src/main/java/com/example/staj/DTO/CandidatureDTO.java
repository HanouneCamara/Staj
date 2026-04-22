package com.example.staj.DTO;

import com.example.staj.Entities.StatutCandidature;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CandidatureDTO {
    private Integer id;
    private LocalDateTime dateCandidature;
    private StatutCandidature statut;

    // Infos de l'offre
    private Integer idOffer;
    private String titreOffre;

    // Infos de l'étudiant
    private Integer idUser;
    private String nomCompletStudent;
    private String cvUrl;
    private String specialite;
}
