package com.example.staj.DTO;

import com.example.staj.Entities.OfferStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class OfferDTO {
    private Integer id;

    private String titre;
    private String description;
    private String domaine;
    private String ville;
    private LocalDate dateDebut;
    private Integer dureeMois;
    private Double remuneration;
    private LocalDateTime datePublication;
    private OfferStatus status;

    private Integer idUser;
    private String nomEntreprise;

}
