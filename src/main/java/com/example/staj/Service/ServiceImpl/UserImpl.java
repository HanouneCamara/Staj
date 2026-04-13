package com.example.staj.Service.ServiceImpl;


import com.example.staj.DTO.AuthRequest;
import com.example.staj.DTO.AuthResponse;
import com.example.staj.DTO.RegisterRequest;
import com.example.staj.DTO.UserProfileDTO;
import com.example.staj.Entities.Company;
import com.example.staj.Entities.Role;
import com.example.staj.Entities.Student;
import com.example.staj.Entities.User;
import com.example.staj.Repository.CompanyRepo;
import com.example.staj.Repository.StudentRepo;
import com.example.staj.Repository.UserRepo;
import com.example.staj.Security.Jwt.JwtService;
import com.example.staj.Service.EmailService;
import com.example.staj.Service.IService.IUser;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Transactional
@Service
public class UserImpl implements IUser {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StudentRepo studentRepo;
    private final CompanyRepo companyRepo;
    private final EmailService emailService;

    public UserImpl(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService, StudentRepo studentRepo, CompanyRepo companyRepo, EmailService emailService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.studentRepo = studentRepo;
        this.companyRepo = companyRepo;
        this.emailService = emailService;
    }

    @Override
    public User register(RegisterRequest request) {
        if (emailExists(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        User user = new User();

        if (request.getRole() == Role.STUDENT){
            Student student = new Student();
            student.setSpecialite(request.getSpecialite());
            student.setNiveauEtude(request.getNiveauEtude());
            student.setCvUrl(request.getCvUrl());
            user = student;
        } else if (request.getRole() == Role.COMPANY){
            Company company = new Company();
            company.setNomEntreprise(request.getNomEntreprise());
            company.setSiret(request.getSiret());
            company.setDomaine(request.getDomaine());
            user = company;
        } else {
            // Pour un ADMIN
            user = new User();
        }
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setTelephone(request.getTelephone());
        user.setVille(request.getVille());
        user.setAdresse(request.getAdresse());
        user.setRole(request.getRole());

        return userRepo.save(user);
    }

    @Override
    public boolean emailExists(String email) {
        return userRepo.findByEmail(email).isPresent();
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Wrong password");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepo.findAll();
    }

    @Override
    public List<Company> getAllCompanies() {
        return companyRepo.findAll();
    }

    @Override
    public User getMyProfile() {
        // recup email user connecté depuis SecurityContext
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        //cherche user complet
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    //get user connecté
    @Override
    public User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé ou non connecté"));
    }


    @Override
    public UserProfileDTO UpdateProfile(RegisterRequest updateData) {
        // recup user connecté
        User currentUser = getMyProfile();
        // update data user
        currentUser.setNom(updateData.getNom());
        currentUser.setPrenom(updateData.getPrenom());
        currentUser.setTelephone(updateData.getTelephone());
        currentUser.setVille(updateData.getVille());
        currentUser.setAdresse(updateData.getAdresse());
        // update data user if user = student
        if (currentUser instanceof Student student){
            student.setSpecialite(updateData.getSpecialite());
            student.setNiveauEtude(updateData.getNiveauEtude());
            student.setCvUrl(updateData.getCvUrl());
        }
        // update data user if user = company
        else if (currentUser instanceof Company company) {
            company.setNomEntreprise(updateData.getNomEntreprise());
            company.setSiret(updateData.getSiret());
            company.setDomaine(updateData.getDomaine());
        }
        User updatedUser = userRepo.save(currentUser);
        return convertToDTO(updatedUser);
    }

    @Override
    public String generateResetToken(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        //generer token unique
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
        userRepo.save(user);

        //contenu du mail
        String resetUrl = "http://localhost:3000/reset-password?token=" + token;
        String message = "Bonjour " + user.getNom() + ",\n\n" +
                "Cliquez sur le lien suivant pour réinitialiser votre mot de passe :\n" +
                resetUrl + "\n\n" +
                "Ce lien est valide pendant 15 minutes.";

        // envoyer mail
        emailService.sendEmail(user.getEmail(), "Réinitialisation de mot de passe", message);

        return "Email envoyé avec succès !";
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        User user = userRepo.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Token de réinitialisation invalide"));

        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Le token a expiré");
        }

        //encoder le nouveau mot de passe
        user.setPassword(passwordEncoder.encode(newPassword));

        user.setResetToken(null);
        user.setResetTokenExpiry(null);

        userRepo.save(user);
    }
    @Scheduled(cron = "0 0 * * * *") //executer au debut de chaque heure
    public void autoCleanupTokens(){
        userRepo.cleanupExpiredTokens(LocalDateTime.now());
        System.out.println("Nettoyage des tokens de réinitialisation terminé à : " + LocalDateTime.now());
    }


    //convert profilUser dto
    public UserProfileDTO convertToDTO(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setIdUser(user.getIdUser());
        dto.setEmail(user.getEmail());
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setTelephone(user.getTelephone());
        dto.setVille(user.getVille());
        dto.setAdresse(user.getAdresse());
        dto.setRole(user.getRole());

        if (user instanceof Student student) {
            dto.setSpecialite(student.getSpecialite());
            dto.setNiveauEtude(student.getNiveauEtude());
            dto.setCvUrl(student.getCvUrl());
        } else if (user instanceof Company company) {
            dto.setNomEntreprise(company.getNomEntreprise());
            dto.setSiret(company.getSiret());
            dto.setDomaine(company.getDomaine());
        }
        return dto;
    }

}
