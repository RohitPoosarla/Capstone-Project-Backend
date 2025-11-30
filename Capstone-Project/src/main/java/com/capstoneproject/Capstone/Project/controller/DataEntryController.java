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

import com.capstoneproject.Capstone.Project.dto.DataEntryGroupedResponse;
import com.capstoneproject.Capstone.Project.dto.DataEntryRequest;
import com.capstoneproject.Capstone.Project.model.ApiResponse;
import com.capstoneproject.Capstone.Project.service.DataEntryService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/data-entries")
@CrossOrigin
public class DataEntryController extends BaseController{

    @Autowired
    private DataEntryService dataEntryService;

    /** ✅ GET all grouped entries */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DataEntryGroupedResponse>>> getAllDataEntries() {
        List<DataEntryGroupedResponse> entries = dataEntryService.getAllGroupedEntries();
        return ResponseEntity.ok(new ApiResponse<>(true, entries, "Data entries fetched successfully"));
    }

    /** ✅ GET grouped entries by technician ID */
    @GetMapping("/technician/{technicianId}")
    public ResponseEntity<ApiResponse<List<DataEntryGroupedResponse>>> getDataEntriesByTechnicianId(
            @PathVariable Integer technicianId) {
        List<DataEntryGroupedResponse> entries = dataEntryService.getGroupedEntriesByTechnicianId(technicianId);
        return ResponseEntity.ok(new ApiResponse<>(true, entries, "Data entries fetched successfully"));
    }

    /** ✅ DELETE entry */
    @Operation(summary = "Delete multiple DataEntries by IDs")
    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> deleteDataEntries(@RequestBody List<Integer> entryIds) {
        try {
            if (entryIds == null || entryIds.isEmpty()) {
                throw new IllegalArgumentException("Entry IDs list cannot be empty");
            }

            dataEntryService.deleteDataEntries(entryIds);
            ApiResponse<String> response = new ApiResponse<>(true, null, "Data entries deleted successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return handleError(e);
        }
    }

    /** ✅ Create Data Entries */
    @PostMapping
    public ResponseEntity<ApiResponse<String>> createDataEntries(@RequestBody DataEntryRequest request) {
        dataEntryService.createDataEntry(request);
        return ResponseEntity.ok(new ApiResponse<>(true, null, "Data entries created successfully"));
    }

    /** ✅ Update Data Entries */
    @PutMapping
    public ResponseEntity<ApiResponse<String>> updateDataEntries(@RequestBody DataEntryRequest request) {
        dataEntryService.updateDataEntry(request);
        return ResponseEntity.ok(new ApiResponse<>(true, null, "Data entries updated successfully"));
    }
}
