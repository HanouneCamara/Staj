package com.example.staj.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "students")
public class Student extends User{
    private String specialite;
    private String cvUrl;

    @Enumerated(EnumType.STRING)
    private NiveauEtude niveauEtude;
}
