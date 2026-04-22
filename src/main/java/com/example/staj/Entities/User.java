package com.example.staj.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUser;

    private String email;

    @Size(min = 8, max = 100)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) //recevoir le mdp au register mais ne l'envoie jamais au client
    private String password;
    private String nom;
    private String prenom;
    private String telephone;
    private String ville;
    private String adresse;

    @Enumerated(EnumType.STRING)
    private Role role;

    @JsonIgnore // On ne veut jamais voir ça dans un JSON
    private String resetToken;
    @JsonIgnore
    private LocalDateTime resetTokenExpiry;
}
