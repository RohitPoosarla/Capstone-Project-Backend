package com.capstoneproject.Capstone.Project.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.capstoneproject.Capstone.Project.dto.UserRequest;
import com.capstoneproject.Capstone.Project.entity.User;
import com.capstoneproject.Capstone.Project.model.ApiResponse;
import com.capstoneproject.Capstone.Project.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "User API", description = "Endpoints for managing and validating users")
@CrossOrigin
@RestController
@RequestMapping("/api/user")
public class UserController extends BaseController{
	
	@Autowired
    private UserService userService;
	
	@Operation(summary = "Validate user by email, number919, and role")
	@PostMapping("/validate")
	public ResponseEntity<ApiResponse<User>> validateUser(@RequestBody UserRequest request) {
	    try {
			User userResponse=userService.validateUser(request.getEmail(), request.getNumber919(), request.getRole());
			return ResponseEntity.ok(new ApiResponse<>(true, userResponse, "User Authentication successfully"));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
	}
	@Operation(summary = "Fetch all users")
    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers( @RequestParam(value = "role", required = false) String role) {
        try {
        	List<User> users;
            if (role != null && !role.isEmpty()) {
                users = userService.getUsersByRole(role);
            } else {
                users = userService.getAllUsers();
            }
			ApiResponse<List<User>> response = new ApiResponse<>(true, users, "Users fetched successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }

    @Operation(summary = "Fetch user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable Integer id) {
        try {
			User user = userService.getUserById(id);
			ApiResponse<User> response = new ApiResponse<>(true, user, "User fetched successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }

    @Operation(summary = "Create new user")
    @PostMapping
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody User user) {
        try {
			User created = userService.createUser(user);
			ApiResponse<User> response = new ApiResponse<>(true, created, "User created successfully");
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }

    @Operation(summary = "Update user by ID")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable Integer id, @RequestBody User user) {
        try {
			User updated = userService.updateUser(id, user);
			ApiResponse<User> response = new ApiResponse<>(true, updated, "User updated successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }

    @Operation(summary = "Delete user by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Integer id) {
        try {
			userService.deleteUser(id);
			ApiResponse<String> response = new ApiResponse<>(true, null, "User deleted successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }
}
