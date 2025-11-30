package com.capstoneproject.Capstone.Project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.capstoneproject.Capstone.Project.entity.BuildingCategory;
import com.capstoneproject.Capstone.Project.entity.BuildingCategoryId;

@Repository
public interface BuildingCategoryRepository extends JpaRepository<BuildingCategory, BuildingCategoryId> {
	List<BuildingCategory> findByBuilding_BuildingId(Integer buildingId);
    void deleteByBuilding_BuildingId(Integer buildingId);
}
