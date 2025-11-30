package com.capstoneproject.Capstone.Project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.capstoneproject.Capstone.Project.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmailAndNumber919AndRole(String email, String number919, String role);
    List<User> findByRoleIgnoreCase(String role);
}
