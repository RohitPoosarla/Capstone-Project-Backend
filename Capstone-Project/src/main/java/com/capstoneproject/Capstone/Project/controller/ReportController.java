package com.capstoneproject.Capstone.Project.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.capstoneproject.Capstone.Project.model.ApiResponse;
import com.capstoneproject.Capstone.Project.service.ReportService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Operation(summary = "Generate report by building, categories, and date range")
    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getReport(
            @RequestParam Integer buildingId,
            @RequestParam List<Integer> categories,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        try {
            List<Map<String, Object>> report =
                    reportService.generateReport(buildingId, categories, startDate, endDate);
            ApiResponse<List<Map<String, Object>>> response =
                    new ApiResponse<>(true, report, "Report generated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<List<Map<String, Object>>> error =
                    new ApiResponse<>(false, null, "Failed to generate report: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}
