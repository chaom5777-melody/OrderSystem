package com.ordersystem.repository;

import com.ordersystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);
    Optional<User> findByOpenid(String openid);
    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameOrPhone(String username, String phone);
}