package com.capstoneproject.Capstone.Project.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.capstoneproject.Capstone.Project.entity.Building;
import com.capstoneproject.Capstone.Project.entity.BuildingCategory;
import com.capstoneproject.Capstone.Project.entity.BuildingCategoryId;
import com.capstoneproject.Capstone.Project.entity.Category;
import com.capstoneproject.Capstone.Project.exception.ResourceNotFoundException;
import com.capstoneproject.Capstone.Project.repository.BuildingCategoryRepository;
import com.capstoneproject.Capstone.Project.repository.BuildingRepository;
import com.capstoneproject.Capstone.Project.repository.CategoryRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
@Transactional
public class BuildingService {

	@Autowired
	private BuildingRepository buildingRepository;

	@Autowired
	private BuildingCategoryRepository buildingCategoryRepository;
	
	@Autowired
	private CategoryRepository categoryRepository;
	
	@PersistenceContext
    private EntityManager entityManager;

	/** ✅ GET all buildings */
	public List<Building> getAllBuildings() {
	    return buildingRepository.findAll();
	}

	/** ✅ GET single building */
	public Building getBuildingById(Integer id) {
	    return buildingRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Building not found with ID: " + id));
	}

	/** ✅ CREATE building (with optional categories) */
	@Transactional
	public Building addBuilding(Building buildingRequest) {

	    // Step 1: Create and save the Building first
	    Building building = new Building();
	    building.setBuildingName(buildingRequest.getBuildingName());
	    building.setIsActive(buildingRequest.getIsActive());
	    building.setLastInspectionDate(buildingRequest.getLastInspectionDate());

	    // Save to generate building_id
	    Building savedBuilding = buildingRepository.save(building);

	    // Step 2: Prepare and save BuildingCategory entries if provided
	    if (buildingRequest.getBuildingCategories() != null && !buildingRequest.getBuildingCategories().isEmpty()) {
	        for (BuildingCategory bcRequest : buildingRequest.getBuildingCategories()) {

	            Integer categoryId = (bcRequest.getId() != null) ? bcRequest.getId().getCategoryId() : null;

	            if (categoryId == null) {
	                throw new IllegalArgumentException("Missing categoryId in buildingCategories");
	            }

	            // Get category reference
	            Category category = categoryRepository.findById(categoryId)
	                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

	            // Create bridge entity
	            BuildingCategory bc = new BuildingCategory();
	            bc.setId(new BuildingCategoryId(savedBuilding.getBuildingId(), categoryId));
	            bc.setBuilding(savedBuilding);
	            bc.setCategory(category);
	            bc.setIsActive(bcRequest.getIsActive());

	            buildingCategoryRepository.save(bc);
	        }
	    }

	    // Step 3: Return the final building with linked categories
	    return savedBuilding;
	}


	/** ✅ UPDATE building and categories */
	public Building updateBuilding(Integer id, Building updatedBuilding) {
	    Building existing = buildingRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Building not found with ID: " + id));

	    // Update fields
	    existing.setBuildingName(updatedBuilding.getBuildingName());
	    existing.setIsActive(updatedBuilding.getIsActive());
	    existing.setLastInspectionDate(updatedBuilding.getLastInspectionDate());

	    Building saved = buildingRepository.save(existing);

	    // Replace categories: delete old → insert new
	    buildingCategoryRepository.deleteByBuilding_BuildingId(id);

	    if (updatedBuilding.getBuildingCategories() != null && !updatedBuilding.getBuildingCategories().isEmpty()) {
	        for (BuildingCategory bc : updatedBuilding.getBuildingCategories()) {
	            Integer categoryId = (bc.getId() != null) ? bc.getId().getCategoryId() : null;

	            if (categoryId == null) {
	                throw new IllegalArgumentException("CategoryId is missing for BuildingCategory entry");
	            }

	            Category categoryRef = entityManager.getReference(Category.class, categoryId);
	            categoryRef.setCategoryId(categoryId);

	            bc.setBuilding(saved);
	            bc.setCategory(categoryRef);
	            bc.setId(new BuildingCategoryId(saved.getBuildingId(), categoryId));

	            buildingCategoryRepository.save(bc);
	        }
	    }

	    return saved;
	}

	/** ✅ DELETE building and linked categories */
	public void deleteBuilding(Integer id) {
	    Building existing = buildingRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Building not found with ID: " + id));

	    // Delete bridge table records first
	    buildingCategoryRepository.deleteByBuilding_BuildingId(id);

	    // Then delete the building itself
	    buildingRepository.delete(existing);
	}

}
