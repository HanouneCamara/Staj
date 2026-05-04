package com.example.staj.Service.ServiceImpl;


import com.example.staj.DTO.*;
import com.example.staj.Entities.Company;
import com.example.staj.Entities.Role;
import com.example.staj.Entities.Student;
import com.example.staj.Entities.User;
import com.example.staj.Repository.*;
import com.example.staj.Security.Jwt.JwtService;
import com.example.staj.Service.EmailService;
import com.example.staj.Service.FileStorageService;
import com.example.staj.Service.IService.IUser;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Transactional
@Service
public class UserImpl implements IUser {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StudentRepo studentRepo;
    private final CompanyRepo companyRepo;
    private final EmailService emailService;
    private final FileStorageService fileStorageService;
    private final OfferRepo offerRepo;
    private final CandidatureRepo candidatureRepo;

    public UserImpl(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService, StudentRepo studentRepo, CompanyRepo companyRepo, EmailService emailService, FileStorageService fileStorageService, OfferRepo offerRepo, CandidatureRepo candidatureRepo) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.studentRepo = studentRepo;
        this.companyRepo = companyRepo;
        this.emailService = emailService;
        this.fileStorageService = fileStorageService;
        this.offerRepo = offerRepo;
        this.candidatureRepo = candidatureRepo;
    }

    @Override
    public User register(RegisterRequest request, MultipartFile cvFile) {
        if (emailExists(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        User user = new User();

        if (request.getRole() == Role.STUDENT){
            Student student = new Student();
            student.setSpecialite(request.getSpecialite());
            student.setNiveauEtude(request.getNiveauEtude());

            //logique pour upload cv
            if (cvFile != null && !cvFile.isEmpty()){
                try {
                    String fileName = fileStorageService.saveFile(cvFile);
                    student.setCvUrl(fileName); // On stocke le nom du fichier généré
                    System.out.println("Fichier sauvegardé : " + fileName);
                } catch (IOException e) {
                    throw new RuntimeException("Erreur lors de la sauvegarde du CV");
                }
            }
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
        return new AuthResponse(token, user.getRole().name());
    }

    @Override
    public List<UserProfileDTO> getAllUsers() {
        List<User> users = userRepo.findAll();
        return users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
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
    public UserProfileDTO UpdateProfile(RegisterRequest updateData, MultipartFile cvFile) {
        // recup user connecté
        User currentUser = getMyProfile();
        // update data user
        currentUser.setNom(updateData.getNom());
        currentUser.setPrenom(updateData.getPrenom());
        currentUser.setTelephone(updateData.getTelephone());
        currentUser.setVille(updateData.getVille());
        currentUser.setAdresse(updateData.getAdresse());
        if (updateData.getPassword() != null && !updateData.getPassword().trim().isEmpty()) {
            currentUser.setPassword(passwordEncoder.encode(updateData.getPassword()));
            System.out.println("Mot de passe mis à jour pour l'utilisateur : " + currentUser.getEmail());
        }
        // update data user if user = student
        if (currentUser instanceof Student student){
            student.setSpecialite(updateData.getSpecialite());
            student.setNiveauEtude(updateData.getNiveauEtude());
            if (cvFile != null && !cvFile.isEmpty()) {
                try {
                    String fileName = fileStorageService.saveFile(cvFile);
                    student.setCvUrl(fileName);
                } catch (IOException e) {
                    throw new RuntimeException("Erreur lors de la mise à jour du CV");
                }
            }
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
        String resetUrl = "http://localhost:4200/reset-password?token=" + token;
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

    @Override
    public void deleteAccount() {
        User user = getAuthenticatedUser();

        if (user instanceof Student student) {
            String cvUrl = student.getCvUrl();
            if (cvUrl != null) {
                try {
                    Path filePath = Paths.get("uploads/cv").resolve(cvUrl);
                    Files.deleteIfExists(filePath);
                    System.out.println("Fichier CV supprimé : " + cvUrl);
                } catch (IOException e) {
                    System.err.println("Impossible de supprimer le fichier CV : " + e.getMessage());
                }
            }
        }

        userRepo.delete(user);

        SecurityContextHolder.clearContext();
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
            dto.setVerified(company.isVerified());
            dto.setSiret(company.getSiret());
            dto.setDomaine(company.getDomaine());
        }
        return dto;
    }

    @Transactional
    public void validateCompany(Integer id) {
        Company company = companyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Entreprise non trouvée avec l'ID : " + id));
        company.setVerified(true);
        companyRepo.save(company);
    }

    public AdminStatsDTO getAdminStats() {
        long students = studentRepo.count();
        long companies = companyRepo.count();
        long offers = offerRepo.count();
        long applications = candidatureRepo.count();

        return new AdminStatsDTO(students, companies, offers, applications);
    }
    @Transactional
    public void deleteUserByAdmin(Integer idUser) {
        User user = userRepo.findById(idUser)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Si c'est un étudiant, on supprime son CV physiquement
        if (user instanceof Student student) {
            String cvUrl = student.getCvUrl();
            if (cvUrl != null) {
                try {
                    Path filePath = Paths.get("uploads/cv").resolve(cvUrl);
                    Files.deleteIfExists(filePath);
                } catch (IOException e) {
                    System.err.println("Erreur suppression CV : " + e.getMessage());
                }
            }
        }
        userRepo.delete(user);
    }
}
