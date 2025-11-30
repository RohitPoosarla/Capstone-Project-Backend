package com.capstoneproject.Capstone.Project.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capstoneproject.Capstone.Project.entity.Category;
import com.capstoneproject.Capstone.Project.repository.CategoryRepository;
import com.capstoneproject.Capstone.Project.repository.DataEntryRepository;

@Service
public class ReportService {

    @Autowired
    private DataEntryRepository dataEntryRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Map<String, Object>> generateReport(
            Integer buildingId,
            List<Integer> categoryIds,
            LocalDate startDate,
            LocalDate endDate) {

        // 1️⃣ Fetch all requested categories (active + inactive)
        List<Category> categories = categoryRepository.findAllById(categoryIds);

        // 2️⃣ Fetch data entries matching filters
        List<Map<String, Object>> rawData =
                dataEntryRepository.findReportData(buildingId, categoryIds, startDate, endDate);

        // 3️⃣ Group data by entryDate
        Map<LocalDate, Map<String, Object>> grouped = new LinkedHashMap<>();

        for (Map<String, Object> row : rawData) {
            LocalDate date = ((LocalDateTime) row.get("entryDate")).toLocalDate();
            String categoryName = (String) row.get("categoryName");
            String dataType = (String) row.get("dataType");
            Object value = row.get("value");

            grouped.putIfAbsent(date, new LinkedHashMap<>());
            Map<String, Object> dateRow = grouped.get(date);
            dateRow.put("entryDate", date);
            dateRow.put(categoryName, parseValue(dataType, value));
        }

        // 4️⃣ Fill in missing categories with default values
        for (Map<String, Object> dateRow : grouped.values()) {
            for (Category cat : categories) {
                dateRow.putIfAbsent(cat.getCategoryName(), getDefaultValue(cat.getDataType()));
            }
        }

        // 5️⃣ Return sorted by date
        return new ArrayList<>(grouped.values());
    }

    private Object parseValue(String type, Object value) {
        if (value == null) return getDefaultValue(type);
        return switch (type.toUpperCase()) {
            case "NUMBER" -> Double.valueOf(value.toString());
            case "BOOLEAN" -> Boolean.parseBoolean(value.toString());
            default -> value.toString();
        };
    }

    private Object getDefaultValue(String type) {
        return switch (type.toUpperCase()) {
            case "NUMBER" -> 0;
            case "BOOLEAN" -> false;
            default -> "";
        };
    }
}
