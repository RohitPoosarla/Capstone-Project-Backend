package com.capstoneproject.Capstone.Project.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.capstoneproject.Capstone.Project.entity.DataEntry;

@Repository
public interface DataEntryRepository extends JpaRepository<DataEntry, Integer> {
    List<DataEntry> findByTechnician_UserId(Integer technicianId);
    
    @Query("SELECT MAX(d.entryDate) FROM DataEntry d WHERE d.building.buildingId = :buildingId")
    LocalDateTime findLatestEntryDateByBuildingId(Integer buildingId);
    
    @Query("""
    	    SELECT new map(
    	        d.entryDate as entryDate,
    	        d.category.categoryId as categoryId,
    	        d.category.categoryName as categoryName,
    	        d.category.dataType as dataType,
    	        d.value as value
    	    )
    	    FROM DataEntry d
    	    WHERE d.building.buildingId = :buildingId
    	      AND d.category.categoryId IN :categoryIds
    	      AND CAST(d.entryDate AS date) BETWEEN :startDate AND :endDate
    	    ORDER BY d.entryDate ASC
    	""")
    	List<Map<String, Object>> findReportData(
    	        @Param("buildingId") Integer buildingId,
    	        @Param("categoryIds") List<Integer> categoryIds,
    	        @Param("startDate") LocalDate startDate,
    	        @Param("endDate") LocalDate endDate);

}
