package com.example.staj.Entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "offres")
public class Offer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String titre;
    private String description;
    private String domaine;
    private String ville;
    private LocalDate dateDebut;
    private Integer dureeMois;
    private Double remuneration;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime datePublication;

    @Enumerated(EnumType.STRING)
    private OfferStatus status = OfferStatus.OUVERTE;

    // relation entité Company
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnoreProperties("offres")
    private Company company;


}
