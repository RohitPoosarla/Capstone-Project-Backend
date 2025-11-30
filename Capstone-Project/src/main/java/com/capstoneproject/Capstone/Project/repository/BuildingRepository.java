package com.capstoneproject.Capstone.Project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.capstoneproject.Capstone.Project.entity.Building;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Integer> {
}
