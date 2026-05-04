package com.example.staj.Repository;

import com.example.staj.Entities.Company;
import com.example.staj.Entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepo extends JpaRepository<Company,Integer> {
    Optional<Company> findBySiret(String siret);
    List<Company> findByDomaine(String domaine);
    List<Company> findByRoleAndIsVerifiedFalse(Role role);
}
