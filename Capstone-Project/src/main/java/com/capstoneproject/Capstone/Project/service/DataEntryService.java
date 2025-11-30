package com.capstoneproject.Capstone.Project.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.capstoneproject.Capstone.Project.dto.DataEntryGroupedResponse;
import com.capstoneproject.Capstone.Project.dto.DataEntryRequest;
import com.capstoneproject.Capstone.Project.entity.Building;
import com.capstoneproject.Capstone.Project.entity.Category;
import com.capstoneproject.Capstone.Project.entity.DataEntry;
import com.capstoneproject.Capstone.Project.entity.User;
import com.capstoneproject.Capstone.Project.exception.ResourceNotFoundException;
import com.capstoneproject.Capstone.Project.repository.BuildingRepository;
import com.capstoneproject.Capstone.Project.repository.CategoryRepository;
import com.capstoneproject.Capstone.Project.repository.DataEntryRepository;
import com.capstoneproject.Capstone.Project.repository.UserRepository;

@Service
@Transactional
public class DataEntryService {

	@Autowired private DataEntryRepository dataEntryRepository;
    @Autowired private BuildingRepository buildingRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private UserRepository userRepository;

    /** ✅ GET all data entries grouped */
    public List<DataEntryGroupedResponse> getAllGroupedEntries() {
        List<DataEntry> entries = dataEntryRepository.findAll();
        if (entries.isEmpty())
            throw new ResourceNotFoundException("No data entries found");

        return groupEntries(entries);
    }

    /** ✅ GET entries by technicianId grouped */
    public List<DataEntryGroupedResponse> getGroupedEntriesByTechnicianId(Integer technicianId) {
        List<DataEntry> entries = dataEntryRepository.findByTechnician_UserId(technicianId);
        if (entries.isEmpty())
            throw new ResourceNotFoundException("No data entries found for Technician ID: " + technicianId);

        return groupEntries(entries);
    }

    /** ✅ DELETE */
    @Transactional
    public void deleteDataEntries(List<Integer> entryIds) {
        // Step 1: Fetch all entries to delete
        List<DataEntry> entriesToDelete = dataEntryRepository.findAllById(entryIds);
        if (entriesToDelete.isEmpty()) {
            throw new ResourceNotFoundException("No data entries found for the provided IDs");
        }

        // Step 2: Collect distinct buildingIds from entries
        Set<Integer> affectedBuildingIds = entriesToDelete.stream()
                .map(entry -> entry.getBuilding().getBuildingId())
                .collect(Collectors.toSet());

        // Step 3: Delete entries
        dataEntryRepository.deleteAll(entriesToDelete);

        // Step 4: For each affected building, find most recent entryDate and update building
        for (Integer buildingId : affectedBuildingIds) {
            LocalDateTime latestDate = dataEntryRepository.findLatestEntryDateByBuildingId(buildingId);

            Building building = buildingRepository.findById(buildingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Building not found with ID: " + buildingId));

            // If there are still entries for this building, update lastInspectionDate
            building.setLastInspectionDate(latestDate);
            buildingRepository.save(building);
        }
    }



    /** ✅ Group entries by (buildingId, technicianId, entryDate) */
    private List<DataEntryGroupedResponse> groupEntries(List<DataEntry> entries) {
        Map<String, List<DataEntry>> grouped = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getBuilding().getBuildingId() + "_" +
                             e.getTechnician().getUserId() + "_" +
                             e.getEntryDate()
                ));

        List<DataEntryGroupedResponse> result = new ArrayList<>();

        for (List<DataEntry> group : grouped.values()) {
            DataEntry first = group.get(0);
            List<DataEntryGroupedResponse.CategoryData> categoryDataList = group.stream()
                    .map(e -> new DataEntryGroupedResponse.CategoryData(
                            e.getEntryId(),
                            e.getCategory().getCategoryId(),
                            e.getValue(),
                            e.getCategory().getDataType()
                    ))
                    .collect(Collectors.toList());

            result.add(new DataEntryGroupedResponse(
                    first.getBuilding().getBuildingId(),
                    first.getTechnician().getUserId(),
                    first.getEntryDate(),
                    categoryDataList
            ));
        }

        return result;
    }
    /** ✅ CREATE Data Entry */
    public void createDataEntry(DataEntryRequest request) {
        saveOrUpdateEntries(request, false);
    }

    /** ✅ UPDATE Data Entry */
    public void updateDataEntry(DataEntryRequest request) {
        saveOrUpdateEntries(request, true);
    }

    private void saveOrUpdateEntries(DataEntryRequest request, boolean isUpdate) {
        // Step 1: Validate building, technician
        Building building = buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() -> new ResourceNotFoundException("Building not found with ID: " + request.getBuildingId()));
        User technician = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found with ID: " + request.getUserId()));

        LocalDateTime entryDate = request.getEntryDate();

        // Step 2: Save DataEntries
        for (DataEntryRequest.CategoryData cat : request.getCategoryData()) {
            Category category = categoryRepository.findById(cat.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + cat.getCategoryId()));

            DataEntry entry;

            if (cat.getEntryId() != null && cat.getEntryId() > 0) {
                // ✅ Try to find existing entry for update
                entry = dataEntryRepository.findById(cat.getEntryId())
                        .orElseThrow(() -> new ResourceNotFoundException("Data entry not found with ID: " + cat.getEntryId()));
            } else {
                // ✅ Create new entry if not exists
                entry = new DataEntry();
                entry.setBuilding(building);
                entry.setTechnician(technician);
                entry.setCategory(category);
            }

            entry.setEntryDate(entryDate);
            entry.setValue(cat.getValue());

            dataEntryRepository.save(entry);
        }

        // Step 3: Update Building.lastInspectionDate
        LocalDateTime currentLastInspection = building.getLastInspectionDate();
        LocalDateTime latestEntryDate = dataEntryRepository.findLatestEntryDateByBuildingId(building.getBuildingId());

        if (!isUpdate) {
            // CREATE → update if lastInspectionDate is before the new entryDate
            if (currentLastInspection == null || currentLastInspection.isBefore(entryDate)) {
                building.setLastInspectionDate(entryDate);
                buildingRepository.save(building);
            }
        } else {
            // UPDATE → pick the latest of DB or request date
            if (latestEntryDate != null && latestEntryDate.isAfter(entryDate)) {
                building.setLastInspectionDate(latestEntryDate);
            } else if (currentLastInspection == null || entryDate.isAfter(currentLastInspection)) {
                building.setLastInspectionDate(entryDate);
            }
            buildingRepository.save(building);
        }
    }
}
