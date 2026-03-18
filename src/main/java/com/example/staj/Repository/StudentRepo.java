package com.example.staj.Repository;

import com.example.staj.Entities.NiveauEtude;
import com.example.staj.Entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepo extends JpaRepository<Student,Integer> {
    List<Student> findBySpecialite(String specialite);
    List<Student> findByNiveauEtude(NiveauEtude niveau);
}
