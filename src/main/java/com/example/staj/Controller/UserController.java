package com.example.staj.Controller;

import com.example.staj.DTO.*;
import com.example.staj.Entities.Company;
import com.example.staj.Entities.Student;
import com.example.staj.Entities.User;
import com.example.staj.Service.ServiceImpl.OfferImpl;
import com.example.staj.Service.ServiceImpl.UserImpl;
import jakarta.mail.Multipart;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserImpl userImpl;

    public UserController(UserImpl userImpl) {
        this.userImpl = userImpl;
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<User> register(@RequestPart("user") RegisterRequest request,
                                         @RequestPart(value = "cv", required = false) MultipartFile cvFile) {
        return ResponseEntity.ok(userImpl.register(request, cvFile));
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        return userImpl.login(request);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserProfileDTO> getAllUsers() {
        return userImpl.getAllUsers();
    }
    @GetMapping("/students")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Student> getAllStudents() {
        return userImpl.getAllStudents();
    }

    @GetMapping("/companies")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Company> getAllCompanies() {
        return userImpl.getAllCompanies();
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile(){
        User user = userImpl.getMyProfile();
        UserProfileDTO dto = userImpl.convertToDTO(user);
        return ResponseEntity.ok(dto);
    }

    @PutMapping(value = "/profile/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserProfileDTO> updateMyProfile(
            @RequestPart("user") RegisterRequest updateData,
            @RequestPart(value = "cv", required = false) MultipartFile cvFile){
        return ResponseEntity.ok(userImpl.UpdateProfile(updateData, cvFile));
    }

    //demander reinitialisation
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email){
        String result = userImpl.generateResetToken(email);
        return ResponseEntity.ok(result); //retourne Email envoyé avec succes
    }
    //valider le nouveau mdp
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request){
        userImpl.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok("Votre mot de passe a été modifié avec succès.");
    }

    @DeleteMapping("/delete-account")
    public ResponseEntity<String> deleteAccount() {
        userImpl.deleteAccount();
        return ResponseEntity.ok("Votre compte et toutes vos données associées ont été supprimés avec succès.");
    }
    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminStatsDTO> getStats() {
        return ResponseEntity.ok(userImpl.getAdminStats());
    }

    @DeleteMapping("/admin/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(@PathVariable Integer id) {
        userImpl.deleteUserByAdmin(id);
        return ResponseEntity.ok("Utilisateur supprimé par l'administrateur.");
    }

    @PutMapping("/admin/validate-company/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> validateCompany(@PathVariable Integer id) {
        userImpl.validateCompany(id);
        return ResponseEntity.ok("L'entreprise a été validée avec succès. Elle peut désormais publier des offres.");
    }

}