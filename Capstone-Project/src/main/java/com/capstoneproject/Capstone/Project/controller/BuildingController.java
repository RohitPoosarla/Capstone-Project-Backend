package com.capstoneproject.Capstone.Project.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.capstoneproject.Capstone.Project.entity.Building;
import com.capstoneproject.Capstone.Project.model.ApiResponse;
import com.capstoneproject.Capstone.Project.service.BuildingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Building API", description = "Manage buildings in the system")
@RestController
@RequestMapping("/api/buildings")
@CrossOrigin
public class BuildingController extends BaseController{

    @Autowired
    private BuildingService buildingService;

    @Operation(summary = "Fetch all buildings")
    @GetMapping
    public ResponseEntity<ApiResponse<List<Building>>> getAllBuildings() {
        try {
			List<Building> buildings = buildingService.getAllBuildings();
			return ResponseEntity.ok(new ApiResponse<>(true, buildings, "Fetched successfully"));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }

    @Operation(summary = "Add a new building")
    @PostMapping
    public ResponseEntity<ApiResponse<Building>> addBuilding(@RequestBody Building building) {
        try {
			Building saved = buildingService.addBuilding(building);
			return ResponseEntity.ok(new ApiResponse<>(true, saved, "Building added successfully"));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }

    @Operation(summary = "Update a building by ID")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Building>> updateBuilding(@PathVariable Integer id, @RequestBody Building building) {
        try {
			Building updated = buildingService.updateBuilding(id, building);
			return ResponseEntity.ok(new ApiResponse<>(true, updated, "Building updated successfully"));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }

    @Operation(summary = "Delete a building by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteBuilding(@PathVariable Integer id) {
        try {
			buildingService.deleteBuilding(id);
			return ResponseEntity.ok(new ApiResponse<>(true, null, "Building deleted successfully"));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			return handleError(e);
		}
    }
}

