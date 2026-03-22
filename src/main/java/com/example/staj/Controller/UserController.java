package com.example.staj.Controller;

import com.example.staj.DTO.AuthRequest;
import com.example.staj.DTO.AuthResponse;
import com.example.staj.DTO.RegisterRequest;
import com.example.staj.DTO.ResetPasswordRequest;
import com.example.staj.Entities.Company;
import com.example.staj.Entities.Student;
import com.example.staj.Entities.User;
import com.example.staj.Service.ServiceImpl.UserImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserImpl userImpl;

    public UserController(UserImpl userImpl) {
        this.userImpl = userImpl;
    }

    @PostMapping("/register")
    public User register(@RequestBody RegisterRequest request) {
        return userImpl.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        return userImpl.login(request);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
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
    public User getProfile(){
        return userImpl.getMyProfile();
    }

    @PutMapping("/profile/update")
    public ResponseEntity<User> updateMyProfile(@RequestBody RegisterRequest updateData){
        return ResponseEntity.ok(userImpl.UpdateProfile(updateData));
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
}