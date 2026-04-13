package com.example.staj.Repository;

import com.example.staj.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;


public interface UserRepo extends JpaRepository<User,Integer> {
    Optional<User> findByEmail(String email);
    Optional<User> findByResetToken(String resetToken);

    //netoyer reset token invalid
    @Modifying
    @Query("UPDATE User u SET u.resetToken = null, u.resetTokenExpiry = null " +
            "WHERE u.resetToken IS NOT NULL AND u.resetTokenExpiry < :now")
    void cleanupExpiredTokens(@Param("now") LocalDateTime now);
}
