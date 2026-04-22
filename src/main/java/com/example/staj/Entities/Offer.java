package com.example.staj.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "offres")
public class Offer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(length = 100)
    private String titre;
    @Column(columnDefinition = "TEXT")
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

    @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Candidature> candidatures;
}
