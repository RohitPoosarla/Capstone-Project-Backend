package com.capstoneproject.Capstone.Project.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RestController;

import com.capstoneproject.Capstone.Project.entity.Category;
import com.capstoneproject.Capstone.Project.model.ApiResponse;
import com.capstoneproject.Capstone.Project.service.CategoryService;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Building Categories API", description = "Manage buildings Categories in the system")
@RestController
@RequestMapping("/api/categories")
@CrossOrigin
public class CategoryController extends BaseController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 🧩 1️⃣ GET all categories
    @GetMapping
    public ResponseEntity<ApiResponse<List<Category>>> getAllCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            return ResponseEntity.ok(new ApiResponse<>(true, categories, "Fetched all categories successfully"));
        } catch (Exception e) {
            return handleError(e);
        }
    }

    // 🧩 2️⃣ GET single category
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> getCategoryById(@PathVariable Integer id) {
        try {
            Category category = categoryService.getCategoryById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, category, "Fetched category successfully"));
        } catch (Exception e) {
            return handleError(e);
        }
    }

    // 🧩 3️⃣ POST – Create
    @PostMapping
    public ResponseEntity<ApiResponse<Category>> createCategory(@RequestBody Category category) {
        try {
            Category saved = categoryService.createCategory(category);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, saved, "Category created successfully"));
        } catch (Exception e) {
            return handleError(e);
        }
    }

    // 🧩 4️⃣ PUT – Update
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> updateCategory(@PathVariable Integer id,
                                                                @RequestBody Category categoryDetails) {
        try {
            Category updated = categoryService.updateCategory(id, categoryDetails);
            return ResponseEntity.ok(new ApiResponse<>(true, updated, "Category updated successfully"));
        } catch (Exception e) {
            return handleError(e);
        }
    }

    // 🧩 5️⃣ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCategory(@PathVariable Integer id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok(new ApiResponse<>(true, "Category deleted successfully", "Success"));
        } catch (Exception e) {
            return handleError(e);
        }
    }
}
