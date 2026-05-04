package com.example.staj.DTO;

import com.example.staj.Entities.NiveauEtude;
import com.example.staj.Entities.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileDTO {
    private Integer idUser;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private String ville;
    private String adresse;
    private Role role;

    private String specialite;
    private NiveauEtude niveauEtude;
    private String nomEntreprise;
    private String siret;
    private String domaine;
    private String cvUrl;
    private boolean isVerified;
}
