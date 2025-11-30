package com.capstoneproject.Capstone.Project.service;

import java.util.List;

import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capstoneproject.Capstone.Project.entity.User;
import com.capstoneproject.Capstone.Project.exception.ResourceNotFoundException;
import com.capstoneproject.Capstone.Project.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User validateUser(String email, String number919, String role) {
        return userRepository.findByEmailAndNumber919AndRole(email, number919, role)
                .filter(User::getIsActive).orElseThrow(()-> new ResourceNotFoundException("User not found or inactive")); // only allow if isActive = true
    	
    }
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            throw new ResourceNotFoundException("No users found");
        }
        return users;
    }

    public List<User> getUsersByRole(String role) {
        List<User> users = userRepository.findByRoleIgnoreCase(role);
        if (users.isEmpty()) {
            throw new ResourceNotFoundException("No users found with role: " + role);
        }
        return users;
    }

    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    public User createUser(User user) throws BadRequestException {
        if (user.getFirstName() == null || user.getEmail() == null || user.getRole() == null) {
            throw new BadRequestException("First name, email, and role are required");
        }
        return userRepository.save(user);
    }

    public User updateUser(Integer id, User updatedUser) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        existing.setFirstName(updatedUser.getFirstName());
        existing.setLastName(updatedUser.getLastName());
        existing.setEmail(updatedUser.getEmail());
        existing.setNumber919(updatedUser.getNumber919());
        existing.setRole(updatedUser.getRole());
        existing.setIsActive(updatedUser.getIsActive());

        return userRepository.save(existing);
    }

    public void deleteUser(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }
}

