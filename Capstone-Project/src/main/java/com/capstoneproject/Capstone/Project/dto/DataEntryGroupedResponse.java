package com.capstoneproject.Capstone.Project.dto;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DataEntryGroupedResponse {
    private Integer buildingId;
    private Integer userId;
    private LocalDateTime entryDate;
    private List<CategoryData> categoryData;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CategoryData {
        private Integer entryId;
        private Integer categoryId;
        private String value;
        private String type;
    }
}
