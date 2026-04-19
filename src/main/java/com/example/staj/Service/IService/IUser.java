package com.example.staj.Service.IService;

import com.example.staj.DTO.AuthRequest;
import com.example.staj.DTO.AuthResponse;
import com.example.staj.DTO.RegisterRequest;
import com.example.staj.DTO.UserProfileDTO;
import com.example.staj.Entities.Company;
import com.example.staj.Entities.Student;
import com.example.staj.Entities.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IUser {

    User register(RegisterRequest request, MultipartFile cvFile);

    UserProfileDTO convertToDTO(User user);

    boolean emailExists(String email);

    AuthResponse login(AuthRequest request);

    List<User> getAllUsers();

    List<Student> getAllStudents();

    List<Company> getAllCompanies();

    User getMyProfile();
    User getAuthenticatedUser(); //get user connecté

    UserProfileDTO UpdateProfile(RegisterRequest updateData, MultipartFile cvFile);

    String generateResetToken(String email);

    void resetPassword(String token, String newPassword);

    void deleteAccount();

}
