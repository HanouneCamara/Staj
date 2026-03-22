package com.example.staj.Service.IService;

import com.example.staj.DTO.AuthRequest;
import com.example.staj.DTO.AuthResponse;
import com.example.staj.DTO.RegisterRequest;
import com.example.staj.Entities.Company;
import com.example.staj.Entities.Student;
import com.example.staj.Entities.User;

import java.util.List;

public interface IUser {

    User register(RegisterRequest request);

    boolean emailExists(String email);

    AuthResponse login(AuthRequest request);

    List<User> getAllUsers();

    List<Student> getAllStudents();

    List<Company> getAllCompanies();

    User getMyProfile();

    User UpdateProfile(RegisterRequest updateData);

    String generateResetToken(String email);

    void resetPassword(String token, String newPassword);


}
