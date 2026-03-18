package com.example.staj.DTO;

import com.example.staj.Entities.NiveauEtude;
import com.example.staj.Entities.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;
    @NotBlank
    private String nom;
    @NotBlank
    private String prenom;
    @NotBlank
    private String telephone;
    @NotBlank
    private String ville;
    @NotBlank
    private String adresse;
    @NotBlank
    private Role role;
    private String specialite;
    private NiveauEtude niveauEtude;
    private String cvUrl;
    private String nomEntreprise;
    private String siret;
    private String domaine;
}
