package com.example.staj.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "companies")
public class Company extends User{
    private String nomEntreprise;

    @Size(min = 14, max = 14)
    private String siret;

    private String domaine;
}
