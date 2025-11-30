package com.capstoneproject.Capstone.Project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Users")
//@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;
    
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "Last_name")
    private String lastName;
    
    @Column(name = "email")
    private String email;
    
    @Column(name = "number_919")
    private String number919;
    
    @Column(name = "role")
    private String role;
    
    @Column(name = "is_active")
    private Boolean isActive;
}